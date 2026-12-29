import {render,screen,cleanup} from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import {describe,it,expect,vi,beforeEach,afterEach} from 'vitest'
import Profile from './Profile.jsx'
import {api} from '../api.js'

vi.mock('../api.js',()=>({api:vi.fn()}))

const profile={email:'a@b.com',name:'Raj',degree:'',branch:'',scale:'Standard 10-point',target:8.5,backlogRule:'replace',
  requiredCredits:160,countFailedCredits:true,passPoints:1,grades:{O:10,A:8,F:0}}
const scales=[{id:null,name:'Standard 10-point',builtIn:true,points:{O:10}}]

beforeEach(()=>{
  api.mockImplementation(async (path,method)=>{
    if(path==='/scales'&&!method)return scales
    if(path==='/share'&&!method)return {enabled:false,token:null}
    if(path==='/share'&&method==='POST')return {enabled:true,token:'tok123'}
    if(path==='/profile'&&method==='PUT')return {...profile,countFailedCredits:false}
    if(path==='/semesters/recalculate')return {updated:2,unchanged:1,skipped:[]}
    return {}
  })
})
afterEach(()=>{cleanup();vi.clearAllMocks()})

describe('Profile',()=>{
  it('explains a grading system that cannot be read',async()=>{
    render(<Profile profile={profile} setProfile={()=>{}}/>)
    await userEvent.type(screen.getByPlaceholderText('My university'),'Mine')
    await userEvent.type(screen.getByPlaceholderText(/S=10/),'S10')
    await userEvent.click(screen.getByRole('button',{name:'Add grading system'}))
    expect(await screen.findByText(/Cannot read "S10"/)).toBeTruthy()
  })

  it('creates a custom grading system',async()=>{
    render(<Profile profile={profile} setProfile={()=>{}}/>)
    await userEvent.type(screen.getByPlaceholderText('My university'),'Mine')
    await userEvent.type(screen.getByPlaceholderText(/S=10/),'S=10, A=9, F=0')
    await userEvent.click(screen.getByRole('button',{name:'Add grading system'}))
    await vi.waitFor(()=>expect(api).toHaveBeenCalledWith('/scales','POST',{name:'Mine',points:{S:10,A:9,F:0}}))
  })

  it('saves the credit rules',async()=>{
    const setProfile=vi.fn()
    render(<Profile profile={profile} setProfile={setProfile}/>)
    await userEvent.click(screen.getByLabelText(/failed subjects/i))
    await userEvent.click(screen.getByRole('button',{name:'Save profile'}))
    await vi.waitFor(()=>expect(api).toHaveBeenCalledWith('/profile','PUT',expect.objectContaining({countFailedCredits:false,passPoints:1})))
    await vi.waitFor(()=>expect(setProfile).toHaveBeenCalled())
  })

  it('recalculates saved grades and reports the result',async()=>{
    render(<Profile profile={profile} setProfile={()=>{}}/>)
    await userEvent.click(screen.getByRole('button',{name:'Recalculate saved grades'}))
    expect(await screen.findByText('Updated 2 subjects')).toBeTruthy()
  })

  it('turns on sharing and shows the public link',async()=>{
    render(<Profile profile={profile} setProfile={()=>{}}/>)
    await userEvent.click(screen.getByRole('button',{name:'Turn on sharing'}))
    const input=await screen.findByDisplayValue(/#\/share\/tok123$/)
    expect(input.readOnly).toBe(true)
    expect(screen.getByRole('button',{name:'Turn off'})).toBeTruthy()
  })
})
