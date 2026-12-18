// The drawn face both sketches share: how it moves, what it seems to be doing, and the lines drawn over it.
// Plain JavaScript with no imports, so a sketch opens with a double click.

const CLOSED_EYES = 0.25
const YAWNING_MOUTH = 0.6
const NODDING_HEAD = 0.3
const MICROSLEEP_MS = 1000
const ASLEEP_MS = 3000
const BLINK_EVERY_MS = 3400
const BLINK_MS = 150
/** A browser pauses a hidden page: on coming back, only this much time counts. */
const LONGEST_STEP_MS = 100

/** Eyes, mouth, smile and gaze go from 0 to 1; the head tilts in radians. */
const AT_REST = { eyes: 1, mouth: 0, tilt: 0, smile: 0, gaze: 0 }
const ACTIONS = {
  closeEyes: { pose: { ...AT_REST, eyes: 0 }, lasts: 4600 },
  yawn: { pose: { ...AT_REST, eyes: 0.4, mouth: 1, tilt: -0.12 }, lasts: 2600 },
  nod: { pose: { ...AT_REST, eyes: 0.1, tilt: 0.5 }, lasts: 1900 },
  smile: { pose: { ...AT_REST, eyes: 0.8, smile: 1 }, lasts: 2600 },
  lookAside: { pose: { ...AT_REST, gaze: 1 }, lasts: 2800 },
}
const SLEEP = {
  awake: { line: '#5DCAA5', tone: 'good' },
  microsleep: { line: '#FAC775', tone: 'warning' },
  asleep: { line: '#F09595', tone: 'bad' },
}

/** Moves the face with the buttons that have `data-action`, and calls `onChange(face)` every time it is drawn. */
function animateFace(onChange) {
  const holdsStill = matchMedia('(prefers-reduced-motion: reduce)').matches
  const face = { ...AT_REST, turn: 0, closedFor: 0, blinking: false, now: performance.now(), elapsed: 0 }
  let action = null
  let actionEnds = 0

  document.querySelectorAll('[data-action]').forEach(button => button.addEventListener('click', () => {
    action = ACTIONS[button.dataset.action]
    actionEnds = performance.now() + action.lasts
  }))

  const draw = now => {
    face.elapsed = Math.min(LONGEST_STEP_MS, now - face.now)
    face.now = now
    if (now > actionEnds) action = null
    face.blinking = !action && now % BLINK_EVERY_MS < BLINK_MS
    const goal = action?.pose ?? { ...AT_REST, eyes: face.blinking ? 0 : 1 }
    const step = Math.min(1, face.elapsed / 80)
    for (const part of Object.keys(AT_REST)) face[part] += (goal[part] - face[part]) * step * (part === 'eyes' ? 1 : 0.55)
    face.turn = (holdsStill ? 0 : 0.2 * Math.sin(now / 1500)) + face.gaze * 0.12
    face.closedFor = face.eyes < CLOSED_EYES ? face.closedFor + face.elapsed : 0
    face.sleep = face.closedFor > ASLEEP_MS ? 'asleep' : face.closedFor > MICROSLEEP_MS ? 'microsleep' : 'awake'
    face.yawning = face.mouth > YAWNING_MOUTH
    face.nodding = face.tilt > NODDING_HEAD
    onChange(face)
    requestAnimationFrame(draw)
  }
  requestAnimationFrame(draw)
}

/** Says in words what the color of the lines says. */
function showState(label, face) {
  const awake = face.yawning ? 'Yawn' : face.nodding ? 'Nod' : 'Awake'
  const text = { awake, microsleep: 'Microsleep', asleep: 'Asleep' }[face.sleep]
  if (label.textContent !== text) label.textContent = text
  label.dataset.tone = SLEEP[face.sleep].tone
}

/** The inside of an SVG of 200 by 280: somebody in front of the camera, and what Argus draws over them. */
function drawFace(face, withMesh) {
  const color = SLEEP[face.sleep].line
  // A place on the face, from -1 to 1 in each direction, once the head turns and tilts.
  const spot = (across, down) => {
    const depth = Math.sqrt(Math.max(0, 1 - across ** 2 - down ** 2))
    const narrowing = down > 0 ? 1 - 0.22 * down ** 2 : 1
    const x = across * narrowing * Math.cos(face.turn) + depth * Math.sin(face.turn) * 0.7
    const y = down * Math.cos(face.tilt) + depth * Math.sin(face.tilt) * 0.7
    return [100 + 52 * x, 138 + 68 * y]
  }
  const ring = (across, down, width, height, count, lift = 0) => Array.from({ length: count }, (_, i) => {
    const angle = (i / count) * 2 * Math.PI
    return spot(across + width * Math.cos(angle), down + height * Math.sin(angle) - lift * Math.cos(angle) ** 2)
  })
  const points = spots => spots.map(([x, y]) => `${x.toFixed(1)},${y.toFixed(1)}`).join(' ')
  const area = (spots, fill) => `<polygon points="${points(spots)}" fill="${fill}"/>`
  const line = (spots, width, shape = 'polyline') =>
    `<${shape} points="${points(spots)}" fill="none" stroke="${color}" stroke-width="${width}" stroke-linejoin="round"/>`
  const outline = (spots, width) => line(spots, width, 'polygon')

  const contour = ring(0, 0, 1, 1, 28)
  const lips = ring(0, 0.52, 0.29 + 0.07 * face.smile, 0.035 + 0.17 * face.mouth, 16, 0.09 * face.smile)
  const eyes = [-1, 1].map(side => ({
    edge: ring(side * 0.42, -0.1, 0.2, 0.015 + 0.085 * face.eyes, 14),
    iris: spot(side * 0.42 + face.gaze * 0.08, -0.1),
    brow: [[0.2, -0.31], [0.34, -0.38], [0.5, -0.38], [0.64, -0.3]]
      .map(([across, down]) => spot(side * across, down - face.mouth * 0.05)),
  }))
  const irisIsSeen = face.eyes > 0.2

  const person = [
    '<rect width="200" height="280" fill="#3E4650"/><ellipse cx="100" cy="286" rx="86" ry="62" fill="#5A6B7D"/>',
    '<rect x="82" y="188" width="36" height="46" fill="#C08F72"/><ellipse cx="100" cy="116" rx="60" ry="66" fill="#2E241F"/>',
    area(contour, '#D9A88A'),
    area(lips, '#A8574F'),
    ...eyes.map(({ edge }) => area(edge, '#F4F1EC')),
    ...eyes.filter(() => irisIsSeen).map(({ iris: [x, y] }) =>
      `<ellipse cx="${x}" cy="${y}" rx="4.6" ry="${Math.min(4.6, 6.5 * face.eyes)}" fill="#4A3A2E"/>`),
  ]

  const rings = [0.28, 0.52, 0.76, 1].map(radius => ring(0, 0, radius, radius, 18))
  const mesh = rings.flatMap((spots, level) => [
    outline(spots, 0.5),
    ...spots.flatMap((from, i) => {
      const inner = rings[level - 1]
      return inner ? [line([from, inner[i]], 0.5), line([from, inner[(i + 1) % 18]], 0.5)] : [line([from, spot(0, 0)], 0.5)]
    }),
  ])

  const [noseX, noseY] = spot(0, 0.16)
  const [tipX, tipY] = [noseX + 78 * Math.sin(face.turn), noseY + 78 * Math.sin(face.tilt)]
  const lines = [
    outline(contour, 1.4),
    ...eyes.flatMap(({ edge, brow }) => [outline(edge, 1.6), line(brow, 1.6)]),
    ...eyes.filter(() => irisIsSeen).map(({ iris: [x, y] }) => `<circle cx="${x}" cy="${y}" r="1.6" fill="${color}"/>`),
    line([spot(0, -0.14), spot(0, 0.16)], 1.4),
    line([spot(-0.14, 0.22), spot(0, 0.27), spot(0.14, 0.22)], 1.4),
    outline(lips, 1.6),
    `<line x1="${noseX}" y1="${noseY}" x2="${tipX}" y2="${tipY}" stroke="#FAC775" stroke-width="2.4" stroke-linecap="round"/>`,
    `<circle cx="${tipX}" cy="${tipY}" r="3.4" fill="#FAC775"/>`,
  ]
  return [...person, ...(withMesh ? ['<g opacity=".6">', ...mesh, '</g>'] : []), ...lines].join('')
}
