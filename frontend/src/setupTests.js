// jsdom has no ResizeObserver, which the Recharts containers expect.
globalThis.ResizeObserver = globalThis.ResizeObserver || class { observe() {} unobserve() {} disconnect() {} }

// Recharts warns that jsdom has no layout; the charts are not what these tests check.
const warn = console.warn, error = console.error
const quiet = (orig) => (...a) => { if (String(a[0]).includes('of chart should be greater than 0')) return; orig(...a) }
console.warn = quiet(warn); console.error = quiet(error)
