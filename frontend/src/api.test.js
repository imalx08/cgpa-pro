import {describe,it,expect,vi,beforeEach,afterEach} from 'vitest'
import {api,setAccessToken} from './api.js'

const res=(status,body)=>({status,ok:status>=200&&status<300,text:async()=>body===undefined?'':JSON.stringify(body),json:async()=>body})

beforeEach(()=>{setAccessToken(null);localStorage.clear()})
afterEach(()=>{vi.unstubAllGlobals()})

describe('api helper',()=>{
  it('sends the access token held in memory',async()=>{
    setAccessToken('tok')
    const f=vi.fn().mockResolvedValue(res(200,{x:1}))
    vi.stubGlobal('fetch',f)
    await api('/summary')
    expect(f.mock.calls[0][1].headers.Authorization).toBe('Bearer tok')
  })

  it('refreshes through the cookie once on 401 and retries with the new token',async()=>{
    setAccessToken('old')
    const f=vi.fn()
      .mockResolvedValueOnce(res(401))
      .mockResolvedValueOnce(res(200,{accessToken:'new',email:'a'}))
      .mockResolvedValueOnce(res(200,{x:1}))
    vi.stubGlobal('fetch',f)
    const d=await api('/summary')
    expect(d.x).toBe(1)
    expect(f.mock.calls[1][0]).toMatch(/\/auth\/refresh$/)
    expect(f.mock.calls[1][1].method).toBe('POST')
    expect(f.mock.calls[2][1].headers.Authorization).toBe('Bearer new')
  })

  it('logs out when the refresh fails',async()=>{
    vi.stubGlobal('fetch',vi.fn().mockResolvedValueOnce(res(401)).mockResolvedValueOnce(res(401)))
    const out=vi.fn();window.addEventListener('logout',out)
    await expect(api('/summary')).rejects.toThrow('Session expired')
    expect(out).toHaveBeenCalled()
  })

  it('throws the server message on validation errors',async()=>{
    vi.stubGlobal('fetch',vi.fn().mockResolvedValue(res(400,{message:'Duplicate subject: Java'})))
    await expect(api('/semesters','POST',{})).rejects.toThrow('Duplicate subject: Java')
  })

  it('never writes tokens to localStorage',async()=>{
    setAccessToken('tok')
    vi.stubGlobal('fetch',vi.fn().mockResolvedValueOnce(res(401)).mockResolvedValueOnce(res(200,{accessToken:'new'})).mockResolvedValueOnce(res(200,{})))
    await api('/summary')
    expect(localStorage.length).toBe(0)
  })
})
