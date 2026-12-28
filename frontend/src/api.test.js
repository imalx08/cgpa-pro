import {describe,it,expect,vi,beforeEach,afterEach} from 'vitest'
import {api} from './api.js'

const res=(status,body)=>({status,ok:status>=200&&status<300,text:async()=>body===undefined?'':JSON.stringify(body),json:async()=>body})

beforeEach(()=>{localStorage.clear()})
afterEach(()=>{vi.unstubAllGlobals()})

describe('api helper',()=>{
  it('sends the access token',async()=>{
    localStorage.setItem('cgpa-token','tok')
    const f=vi.fn().mockResolvedValue(res(200,{x:1}))
    vi.stubGlobal('fetch',f)
    await api('/summary')
    expect(f.mock.calls[0][1].headers.Authorization).toBe('Bearer tok')
  })

  it('refreshes the token once on 401 and retries',async()=>{
    localStorage.setItem('cgpa-token','old');localStorage.setItem('cgpa-refresh','r1')
    const f=vi.fn()
      .mockResolvedValueOnce(res(401))
      .mockResolvedValueOnce(res(200,{accessToken:'new',refreshToken:'r2',email:'a'}))
      .mockResolvedValueOnce(res(200,{x:1}))
    vi.stubGlobal('fetch',f)
    const d=await api('/summary')
    expect(d.x).toBe(1)
    expect(localStorage.getItem('cgpa-token')).toBe('new')
    expect(localStorage.getItem('cgpa-refresh')).toBe('r2')
  })

  it('logs out when the refresh fails',async()=>{
    localStorage.setItem('cgpa-token','old');localStorage.setItem('cgpa-refresh','bad')
    vi.stubGlobal('fetch',vi.fn().mockResolvedValueOnce(res(401)).mockResolvedValueOnce(res(401)))
    const out=vi.fn();window.addEventListener('logout',out)
    await expect(api('/summary')).rejects.toThrow('Session expired')
    expect(out).toHaveBeenCalled()
  })

  it('throws the server message on validation errors',async()=>{
    vi.stubGlobal('fetch',vi.fn().mockResolvedValue(res(400,{message:'Duplicate subject: Java'})))
    await expect(api('/semesters','POST',{})).rejects.toThrow('Duplicate subject: Java')
  })
})
