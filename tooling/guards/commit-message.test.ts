import assert from 'node:assert/strict'
import { describe, test } from 'node:test'
import { commitMessageProblems } from './commit-message.ts'

const LONGEST = `feat: ${'a'.repeat(94)}`

describe('commit messages', () => {
  const accepted = [
    'feat(drowsiness): warn when the eyes stay closed',
    'fix!: keep the camera off in the background',
    'feat: open the app on the phone (#3)',
    "Merge branch 'develop' into feature/drowsiness",
    'docs: explain the panel\n\nWhy, in the body.',
    '# Written by git\nfeat: draw the eyes\n# Co-authored-by: lines git shows are not part of it\n',
    'docs: say why commits carry no co-authored-by: lines',
    LONGEST,
  ]
  for (const message of accepted) {
    test(`accepts ${JSON.stringify(message)}`, () => assert.deepEqual(commitMessageProblems(message), []))
  }

  const refused: [message: string, reason: string][] = [
    ['', 'type(scope): summary'],
    ['Draw the eyes', 'type(scope): summary'],
    ['feat: Draw the eyes', 'type(scope): summary'],
    ['feat(drowsiness): draw the eyes.', 'type(scope): summary'],
    ['update: draw the eyes', 'type(scope): summary'],
    ['Last Merge of the day', 'type(scope): summary'],
    ['fixes #12', 'type(scope): summary'],
    ['# only a comment', 'type(scope): summary'],
    [`${LONGEST}a`, 'longer than 100'],
    ['feat: draw the eyes\n\nCo-Authored-By: Someone <someone@example.com>', 'attribution'],
    ['feat: draw the eyes\n\nGenerated with the help of Claude', 'attribution'],
  ]
  for (const [message, reason] of refused) {
    test(`refuses ${JSON.stringify(message)}`, () => {
      const problems = commitMessageProblems(message)
      assert.equal(problems.length, 1)
      assert.ok(problems[0]?.includes(reason), problems[0])
    })
  }
})
