import {describe,it,expect} from 'vitest'
import {findCombos,finalCgpa,neededPoints} from './predict.js'

const levels=[{grade:'A',gp:8},{grade:'B',gp:6},{grade:'F',gp:0}]

describe('neededPoints',()=>{
  it('is the target times total credits minus the points already banked',()=>{
    expect(neededPoints(8,10,8.5,[{credits:4},{credits:2}])).toBeCloseTo(8.5*16-80)
  })
})

describe('finalCgpa',()=>{
  it('blends the old record with the chosen grades',()=>{
    expect(finalCgpa(8,10,[{credits:4}],()=>8)).toBeCloseTo(8)
    expect(finalCgpa(0,0,[{credits:2},{credits:2}],()=>10)).toBeCloseTo(10)
  })
})

describe('findCombos',()=>{
  const subs=[{credits:4},{credits:2}]
  it('returns the easiest combinations that still reach the target',()=>{
    const r=findCombos(subs,levels,40,3)
    expect(r).toHaveLength(3)
    expect(r[0].grades).toEqual(['B','A'])
    expect(r.every(c=>c.points>=40)).toBe(true)
  })
  it('returns an empty list when the target is out of reach',()=>{
    expect(findCombos(subs,levels,100)).toEqual([])
  })
  it('returns null when the search would be too large',()=>{
    expect(findCombos(Array.from({length:12},()=>({credits:3})),levels,10)).toBeNull()
  })
})
