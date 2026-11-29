export const ADDONS = ['hilt', 'room', 'retrofit', 'datastore', 'coil']
const MARKER = /^(?:\/\/|#)\s*@([\w!,]+)$|^<!--\s*@([\w!,]+)\s*-->$/

function holds(condition, flags) {
  if (condition.startsWith('!')) return !flags.has(condition.slice(1))
  if (condition.includes(',')) return condition.split(',').some((flag) => flags.has(flag))
  return flags.has(condition)
}

export function applyMarkers(text, flags, file = '') {
  const stack = []
  let out = ''
  for (const line of text.split(/(?<=\n)/)) {
    const match = MARKER.exec(line.trim())
    if (match) {
      const condition = match[1] ?? match[2]
      if (condition === 'end') {
        if (stack.length === 0) throw new Error(`Unbalanced marker in ${file}`)
        stack.pop()
      } else {
        // "!" negates a single name only, so "!a,b" fails as the unknown name "!a".
        const names = /^![^,]+$/.test(condition) ? [condition.slice(1)] : condition.split(',')
        for (const name of names) {
          if (!ADDONS.includes(name)) throw new Error(`Unknown marker "@${name}" in ${file}`)
        }
        stack.push(holds(condition, flags))
      }
      continue
    }
    if (stack.every(Boolean)) out += line
  }
  if (stack.length > 0) throw new Error(`Unbalanced marker in ${file}`)
  return out
}
