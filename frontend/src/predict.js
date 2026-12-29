/** Points a semester must earn so that the final CGPA reaches the target. */
export const neededPoints = (cgpa, credits, target, subjects) =>
  target * (credits + subjects.reduce((t, s) => t + s.credits, 0)) - cgpa * credits

/** Final CGPA if every subject gets the grade chosen by gpOf(subject). */
export function finalCgpa(cgpa, credits, subjects, gpOf) {
  const c = subjects.reduce((t, s) => t + s.credits, 0)
  const p = subjects.reduce((t, s) => t + s.credits * gpOf(s), 0)
  return credits + c ? (cgpa * credits + p) / (credits + c) : 0
}

/**
 * Searches grade combinations that earn at least `need` points.
 * levels: [{grade, gp}] with distinct grade points. Returns the `limit` easiest combinations
 * (lowest total of grade points first), [] if the target is out of reach, or null if the search is too big.
 */
export function findCombos(subjects, levels, need, limit = 3) {
  const n = subjects.length
  if (!n || !levels.length) return []
  if (Math.pow(levels.length, n) > 400000) return null
  const top = Math.max(...levels.map(l => l.gp))
  const rest = Array(n + 1).fill(0)
  for (let i = n - 1; i >= 0; i--) rest[i] = rest[i + 1] + subjects[i].credits * top
  const found = [], pick = Array(n)
  const walk = (i, points, effort) => {
    if (points + rest[i] < need - 1e-9) return
    if (i === n) { found.push({ grades: pick.map(l => l.grade), points, effort }); return }
    for (const l of levels) { pick[i] = l; walk(i + 1, points + subjects[i].credits * l.gp, effort + l.gp) }
  }
  walk(0, 0, 0)
  found.sort((a, b) => a.effort - b.effort || a.points - b.points)
  return found.slice(0, limit)
}
