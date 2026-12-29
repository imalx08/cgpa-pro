import {render,screen,cleanup} from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import {describe,it,expect,vi,beforeEach,afterEach} from 'vitest'
import Calculator from './Calculator.jsx'
import {api} from '../api.js'

vi.mock('../api.js',()=>({api:vi.fn()}))

const profile={grades:{O:10,A:8,F:0},target:8.5,countFailedCredits:true,passPoints:1}
const result={sgpa:9,cgpa:8.65,totalCredits:11,requiredSgpa:8,achievable:true,bestCase:9,worstCase:7,predictedFinal:8.7,progress:90,perfectCgpa:9.5}
const normal=async path=>path==='/summary'?{cgpa:0,credits:0}:path==='/analyze'?result:{}

beforeEach(()=>{api.mockImplementation(normal)})
afterEach(()=>{cleanup();vi.clearAllMocks();vi.unstubAllGlobals()})

describe('Calculator',()=>{
  it('shows the CGPA calculated by the server',async()=>{
    render(<Calculator profile={profile}/>)
    expect(await screen.findByText('8.65')).toBeTruthy()
  })

  it('"All O" sets every subject to the top grade and sends the credit rules',async()=>{
    render(<Calculator profile={profile}/>)
    await userEvent.click(screen.getByRole('button',{name:/All O/}))
    await vi.waitFor(()=>{
      const body=api.mock.calls.filter(c=>c[0]==='/analyze').at(-1)[2]
      expect(body.subjects.every(x=>x.gp===10)).toBe(true)
      expect(body.countFailed).toBe(true)
      expect(body.passGp).toBe(1)
    })
  })

  it('saves the semester with default subject names',async()=>{
    vi.stubGlobal('prompt',()=> 'Sem 1')
    render(<Calculator profile={profile}/>)
    await userEvent.click(screen.getByRole('button',{name:'Save as semester'}))
    await vi.waitFor(()=>expect(api).toHaveBeenCalledWith('/semesters','POST',expect.objectContaining({name:'Sem 1'})))
    const body=api.mock.calls.find(c=>c[0]==='/semesters')[2]
    expect(body.subjects[0]).toEqual({name:'Subject 1',code:'',credits:4,grade:'A'})
    expect(await screen.findByText(/Saved to Semesters/)).toBeTruthy()
  })

  it('shows the server message when saving fails',async()=>{
    api.mockImplementation(async path=>{if(path==='/semesters')throw new Error('Duplicate subject: Java');return normal(path)})
    vi.stubGlobal('prompt',()=> 'Sem 1')
    render(<Calculator profile={profile}/>)
    await userEvent.click(screen.getByRole('button',{name:'Save as semester'}))
    expect(await screen.findByText('Duplicate subject: Java')).toBeTruthy()
  })
})
