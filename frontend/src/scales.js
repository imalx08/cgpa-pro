export const SCALES = {
  'Standard 10-point': { O: 10, 'A+': 9, A: 8, 'B+': 7, B: 6, C: 5, P: 4, F: 0 },
  JNTUH: { O: 10, 'A+': 9, A: 8, B: 7, C: 6, D: 5, F: 0 },
}
export const DEF = 'Standard 10-point'
export const f = (n, d = 2) => Number.isFinite(n) ? n.toFixed(d) : '–'
