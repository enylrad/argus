// The drawn face: how it poses, how the camera of the phone sees it, and the lines Argus draws over it.
// MediaPipe finds it and measures it well (docs/research/live-checks.md), so the one of core/testing starts from here.
// Plain JavaScript with no imports, so a sketch opens with a double click. It needs drawn-face-points.js.

/** The analyzed image, held upright, and the front lens of a Pixel 6a in pixels of that image. */
const IMAGE = { width: 480, height: 640, focal: 435.5 }

/** Degrees, centimeters, and parts of the face from 0 to 1. Left is always the left of the person. */
const AT_REST = {
  turn: 0, tilt: 0, lean: 0, distance: 42, left: 1, right: 1, mouth: 0, smile: 0, brows: 0, gaze: 0,
}

const EYES = {
  right: {
    corners: [33, 133],
    upper: [246, 161, 160, 159, 158, 157, 173],
    lower: [7, 163, 144, 145, 153, 154, 155],
    iris: 468,
  },
  left: {
    corners: [263, 362],
    upper: [466, 388, 387, 386, 385, 384, 398],
    lower: [249, 390, 373, 374, 380, 381, 382],
    iris: 473,
  },
}
const LIPS = {
  corners: [61, 291],
  innerCorners: [78, 308],
  upper: { outer: [185, 40, 39, 37, 0, 267, 269, 270, 409], inner: [191, 80, 81, 82, 13, 312, 311, 310, 415] },
  lower: { outer: [146, 91, 181, 84, 17, 314, 405, 321, 375], inner: [95, 88, 178, 87, 14, 317, 402, 318, 324] },
}
const BROWS = [[70, 63, 105, 66, 107, 55, 65, 52, 53, 46], [300, 293, 334, 296, 336, 285, 295, 282, 283, 276]]
const NOSE_TIP = 4
const CHEEKS = [234, 454]
const IRIS_RADIUS = 0.585
/** The eyes of the average face are a little closed. */
const WIDE_OPEN = 1.43
const JAW_DEGREES = 15
/** In a face of fewer dp across, the mesh would be a stain. */
const SMALLEST_MESH = 80
/** A lid covers the iris of an eye that is less open. */
const IRIS_HIDES = 0.2

const LOOK = {
  room: '#3E4650', shirt: '#5A6B7D', hair: '#2E241F', skin: [217, 168, 138],
  lips: '#A8574F', mouth: '#3A1512', white: '#EDE8E1', iris: '#4A3A2E', pupil: '#120D0A',
}
/** The colors of the lines, the same in light and in dark, because what is behind them is a camera. */
const TONES = {
  good: '#5DCAA5', warning: '#FAC775', bad: '#F09595', unknown: '#F5F4ED', arrow: '#F5F4ED', edge: '#04241E',
}

const radians = degrees => degrees * Math.PI / 180
const between = (from, to, share) => from + (to - from) * share
const ramp = (from, to, value) => {
  const share = Math.min(1, Math.max(0, (value - from) / (to - from)))
  return share * share * (3 - 2 * share)
}
const inGroupsOf = (size, list) =>
  Array.from({ length: list.length / size }, (_, i) => list.slice(i * size, (i + 1) * size))
const AVERAGE = inGroupsOf(3, FACE.points)

/** The 478 points in that pose, in centimeters and with the head straight. */
function pose(change) {
  const points = AVERAGE.map(point => [...point])
  for (const [side, eye] of Object.entries(EYES)) moveEye(points, eye, change[side], change.gaze)
  closeLips(points, change.mouth)
  dropJaw(points, change.mouth)
  pullCorners(points, change.smile)
  for (const brow of BROWS.flat()) points[brow][1] += 0.5 * change.brows
  return points
}

function moveEye(points, { corners, upper, lower, iris }, openness, gaze) {
  const [from, to] = corners.map(corner => AVERAGE[corner])
  for (const lid of [...upper, ...lower]) {
    const along = (AVERAGE[lid][0] - from[0]) / (to[0] - from[0])
    const level = between(from[1], to[1], along)
    const closed = level - 0.5 * along * (1 - along)
    points[lid][1] = between(closed, level + (AVERAGE[lid][1] - level) * WIDE_OPEN, openness)
  }
  const [x, y, z] = [
    between(from[0], to[0], 0.5) + 0.4 * gaze, between(from[1], to[1], 0.5) + 0.04, AVERAGE[upper[3]][2] + 0.05,
  ]
  points[iris] = [x, y, z]
  ;[[1, 0], [0, 1], [-1, 0], [0, -1]].forEach(([aside, up], i) => {
    points[iris + 1 + i] = [x + aside * IRIS_RADIUS, y + up * IRIS_RADIUS, z]
  })
}

/** The lips of the average face are a little apart: at rest they meet. */
function closeLips(points, mouth) {
  LIPS.upper.inner.forEach((upper, i) => {
    const pair = [points[upper], points[LIPS.lower.inner[i]]]
    const middle = between(pair[0][1], pair[1][1], 0.5)
    for (const lip of pair) lip[1] = between(middle, lip[1], Math.min(1, 0.12 + mouth * 2))
  })
}

/** The lower lip and the chin go down around an axis at the ears. */
function dropJaw(points, mouth) {
  const still = new Set([...LIPS.upper.inner, ...LIPS.upper.outer, ...LIPS.corners, ...LIPS.innerCorners])
  const lowerLip = new Set([...LIPS.lower.inner, ...LIPS.lower.outer])
  points.slice(0, AVERAGE.length).forEach((point, index) => {
    if (still.has(index)) return
    const share = lowerLip.has(index) ? 1 - 0.35 * ramp(1.2, 2.5, Math.abs(point[0])) : ramp(-3.6, -5.6, point[1])
    const angle = radians(JAW_DEGREES * mouth) * share
    const [y, z] = [point[1] - 1, point[2] + 1]
    point[1] = 1 + y * Math.cos(angle) - z * Math.sin(angle)
    point[2] = -1 + y * Math.sin(angle) + z * Math.cos(angle)
  })
}

function pullCorners(points, smile) {
  for (const corner of LIPS.corners) {
    const [x, y, z] = points[corner]
    for (const point of points.slice(0, AVERAGE.length)) {
      const away = (point[0] - x) ** 2 + (point[1] - y) ** 2 + (point[2] - z) ** 2
      const pull = smile * Math.exp(-away / 1.6)
      point[0] += Math.sign(x) * 0.45 * pull
      point[1] += 0.55 * pull
    }
  }
}

/** Where each point falls in the image, with its place in front of the camera behind. */
function see(points, { turn, tilt, lean, distance }) {
  const [about, up, aside] = [turn, tilt, lean].map(radians)
  return points.map(([x, y, z]) => {
    const leaned = [x * Math.cos(aside) + y * Math.sin(aside), -x * Math.sin(aside) + y * Math.cos(aside)]
    const tilted = [leaned[1] * Math.cos(up) + z * Math.sin(up), -leaned[1] * Math.sin(up) + z * Math.cos(up)]
    const place = [
      leaned[0] * Math.cos(about) + tilted[1] * Math.sin(about),
      tilted[0],
      -leaned[0] * Math.sin(about) + tilted[1] * Math.cos(about),
    ]
    const scale = IMAGE.focal / (distance - place[2])
    return [IMAGE.width / 2 + scale * place[0], IMAGE.height / 2 - scale * place[1], place]
  })
}

const written = points => points.map(([x, y]) => `${x.toFixed(1)},${y.toFixed(1)}`).join(' ')
const area = (points, fill) => `<polygon points="${written(points)}" fill="${fill}"/>`
const skin = light => `rgb(${LOOK.skin.map(part => Math.round(Math.min(255, part * light)))})`
/** Every eye needs a name of its own: several faces can share a page. */
let eyesDrawn = 0

/** The room and the person, as the camera sees them. */
function drawPerson(seen, change) {
  const path = indexes => indexes.map(index => seen[index])
  const scale = IMAGE.focal / change.distance
  const [head, chin] = see([[0, 1.2, -3], [0, -8, -2]], change)
  const [[chestX, chestY]] = see([[0, -27, -6]], { ...AT_REST, distance: change.distance })
  const neck = [
    [chin[0] - scale * 5, chin[1] - scale * 3], [chin[0] + scale * 5, chin[1] - scale * 3],
    [chestX + scale * 6.5, chestY - scale * 10], [chestX - scale * 6.5, chestY - scale * 10],
  ]
  const edgeOfMouth = [LIPS.corners[0], ...LIPS.upper.outer, LIPS.corners[1], ...[...LIPS.lower.outer].reverse()]
  const inMouth = [LIPS.innerCorners[0], ...LIPS.upper.inner, LIPS.innerCorners[1], ...[...LIPS.lower.inner].reverse()]
  const outline = indexes => `M${written(path(indexes)).replace(/ /g, 'L')}Z`
  return [
    `<rect width="${IMAGE.width}" height="${IMAGE.height}" fill="${LOOK.room}"/>`,
    `<path d="M${chestX - scale * 22} ${IMAGE.height}V${chestY}a${scale * 22} ${scale * 13} 0 0 1 ${scale * 44} 0` +
      `V${IMAGE.height}Z" fill="${LOOK.shirt}"/>`,
    area(neck, skin(0.72)),
    `<ellipse cx="${head[0]}" cy="${head[1]}" rx="${scale * 9.2}" ry="${scale * 11.4}" fill="${LOOK.hair}"` +
      ` transform="rotate(${change.lean} ${head[0]} ${head[1]})"/>`,
    ...drawSkin(path),
    area(path(inMouth), LOOK.mouth),
    `<path d="${outline(edgeOfMouth)}${outline(inMouth)}" fill="${LOOK.lips}" fill-rule="evenodd"/>`,
    ...see([[-0.75, -1.72, 5.9], [0.75, -1.72, 5.9]], change).map(([x, y]) =>
      `<ellipse cx="${x}" cy="${y}" rx="${scale * 0.3}" ry="${scale * 0.14}" fill="${skin(0.42)}"/>`),
    ...Object.values(EYES).map(eye => drawEye(seen, eye, path, scale)),
    ...BROWS.map(brow => area(path(brow), LOOK.hair)),
  ].join('')
}

/** The triangles that face the camera, from the furthest to the nearest, each with the light that falls on it. */
function drawSkin(path) {
  return inGroupsOf(3, FACE.triangles).flatMap(corners => {
    const [a, b, c] = path(corners)
    if ((b[0] - a[0]) * (c[1] - a[1]) >= (b[1] - a[1]) * (c[0] - a[0])) return []
    const [u, v] = [b, c].map(end => end[2].map((part, i) => part - a[2][i]))
    const normal = [u[1] * v[2] - u[2] * v[1], u[2] * v[0] - u[0] * v[2], u[0] * v[1] - u[1] * v[0]]
    const light = (-0.35 * normal[0] + 0.45 * normal[1] + 0.82 * normal[2]) / Math.hypot(...normal)
    const color = skin(0.62 + 0.42 * Math.max(0, light))
    const drawn =
      `<polygon points="${written([a, b, c])}" fill="${color}" stroke="${color}" stroke-width=".6"/>`
    return [{ depth: a[2][2] + b[2][2] + c[2][2], drawn }]
  }).sort((one, other) => one.depth - other.depth).map(({ drawn }) => drawn)
}

function drawEye(seen, { corners: [outer, inner], upper, lower, iris }, path, scale) {
  const id = `eye${eyesDrawn++}`
  const edge = path([outer, ...upper, inner, ...[...lower].reverse()])
  const [x, y, radius] = circleOf(seen, iris)
  return [
    `<clipPath id="${id}"><polygon points="${written(edge)}"/></clipPath>`,
    area(edge, LOOK.white),
    `<g clip-path="url(#${id})"><circle cx="${x}" cy="${y}" r="${radius}" fill="${LOOK.iris}"/>`,
    `<circle cx="${x}" cy="${y}" r="${radius * 0.45}" fill="${LOOK.pupil}"/></g>`,
    `<polyline points="${written(path([outer, ...upper, inner]))}" fill="none" stroke="${LOOK.hair}"`,
    ` stroke-width="${scale * 0.14}" stroke-linecap="round"/>`,
  ].join('')
}

/** The center of an iris and its radius. */
function circleOf(seen, iris) {
  const [x, y] = seen[iris]
  return [x, y, Math.hypot(seen[iris + 2][0] - x, seen[iris + 2][1] - y)]
}

/** The lines, as wide as the size of the face asks. [unit] is how many pixels of the image a dp of the screen is. */
function drawLines(seen, change, unit, { contour, mesh, arrow }, tone = 'good') {
  const [right, left] = CHEEKS.map(cheek => seen[cheek])
  const face = Math.hypot(right[0] - left[0], right[1] - left[1])
  const width = Math.min(2.2 * unit, Math.max(0.6 * unit, 0.009 * face))
  const path = lines =>
    inGroupsOf(2, lines).map(ends => `M${written(ends.map(index => seen[index])).replace(' ', 'L')}`).join('')
  const stroke = (d, color, size, opacity = 1) =>
    `<path d="${d}" fill="none" stroke="${color}" stroke-width="${size}" stroke-opacity="${opacity}"` +
    ' stroke-linecap="round"/>'
  const edged = (d, color, size) => stroke(d, TONES.edge, size + 1.1 * width, 0.55) + stroke(d, color, size)
  const { leftIris, rightIris, ...edges } = FACE.groups
  const irises = Object.entries(EYES).filter(([side]) => change[side] > IRIS_HIDES).map(([, { iris }]) => {
    const [x, y, radius] = circleOf(seen, iris)
    const half = `a${radius} ${radius} 0 1 0`
    return `M${x - radius} ${y}${half} ${2 * radius} 0${half} ${-2 * radius} 0`
  }).join('')
  return [
    mesh && face > SMALLEST_MESH * unit ? stroke(path(FACE.mesh), TONES[tone], 0.4 * width, 0.4) : '',
    contour ? edged(Object.values(edges).map(path).join('') + irises, TONES[tone], width) : '',
    arrow ? drawArrow(seen[NOSE_TIP], 0.75 * face, change, width, edged) : '',
  ].join('')
}

/** It goes from the nose to where the head points: the longer, the more it is turned. */
function drawArrow(nose, reach, { turn, tilt }, width, edged) {
  const tip = [nose[0] + reach * Math.sin(radians(turn)), nose[1] - reach * Math.sin(radians(tilt))]
  return edged(`M${written([nose, tip]).replace(' ', 'L')}`, TONES.arrow, 1.6 * width) +
    `<circle cx="${tip[0]}" cy="${tip[1]}" r="${2.4 * width}" fill="${TONES.arrow}" stroke="${TONES.edge}"` +
    ` stroke-opacity=".55" stroke-width="${0.6 * width}"/>`
}
