import {render,screen,cleanup} from '@testing-library/react'
import {MemoryRouter,Routes,Route} from 'react-router-dom'
import {describe,it,expect,vi,afterEach} from 'vitest'
import PublicView from './PublicView.jsx'

afterEach(()=>{cleanup();vi.unstubAllGlobals()})
const page=()=>render(<MemoryRouter initialEntries={['/share/tok']}><Routes><Route path="/share/:token" element={<PublicView/>}/></Routes></MemoryRouter>)

describe('PublicView',()=>{
  it('shows the shared results without a login',async()=>{
    const f=vi.fn().mockResolvedValue({ok:true,status:200,json:async()=>({name:'Raj',degree:'B.Tech',branch:'CSE',
      summary:{cgpa:8.4,credits:20,best:'Sem 1',bestSgpa:9,lowest:'Sem 2',lowestSgpa:6,
        semesters:[{id:1,name:'Sem 1',sgpa:9,credits:10,cgpa:9},{id:2,name:'Sem 2',sgpa:6,credits:10,cgpa:8.4}]}})})
    vi.stubGlobal('fetch',f)
    page()
    expect(await screen.findByText('Raj')).toBeTruthy()
    expect(screen.getAllByText('8.40').length).toBeGreaterThan(0)
    expect(f.mock.calls[0][0]).toMatch(/\/public\/tok$/)
    expect(f.mock.calls[0][1]).toBeUndefined()   // plain GET, no Authorization header
  })

  it('says so when the link is not active',async()=>{
    vi.stubGlobal('fetch',vi.fn().mockResolvedValue({ok:false,status:404}))
    page()
    expect(await screen.findByText('This link is not active.')).toBeTruthy()
  })
})
