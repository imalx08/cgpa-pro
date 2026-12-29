import {render,screen,cleanup} from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import {describe,it,expect,vi,beforeEach,afterEach} from 'vitest'
import Semesters from './Semesters.jsx'
import {api} from '../api.js'

vi.mock('../api.js',()=>({api:vi.fn()}))

const profile={grades:{O:10,A:8,F:0}}
const semesters=[{id:1,name:'Sem 1',subjects:[{id:10,name:'Java',code:'C1',credits:4,grade:'A',gp:8}]}]

beforeEach(()=>{api.mockImplementation(async path=>path==='/semesters'?semesters:{})})
afterEach(()=>{cleanup();vi.clearAllMocks();vi.unstubAllGlobals()})

describe('Semesters',()=>{
  it('lists a semester with its SGPA',async()=>{
    render(<Semesters profile={profile}/>)
    expect(await screen.findByDisplayValue('Sem 1')).toBeTruthy()
    expect(screen.getByText('8.00')).toBeTruthy()
  })

  it('saves edits in place, sending only the grade letter',async()=>{
    render(<Semesters profile={profile}/>)
    const input=await screen.findByDisplayValue('Java')
    await userEvent.clear(input)
    await userEvent.type(input,'Algorithms')
    await userEvent.click(screen.getByRole('button',{name:'Save changes'}))
    await vi.waitFor(()=>expect(api).toHaveBeenCalledWith('/semesters/1','PUT',
      {name:'Sem 1',subjects:[{name:'Algorithms',code:'C1',credits:4,grade:'A'}]}))
    expect(await screen.findByText('Saved ✓')).toBeTruthy()
  })

  it('shows the validation message from the server',async()=>{
    api.mockImplementation(async (path,method)=>{
      if(method==='PUT')throw new Error('Duplicate subject: Java')
      return path==='/semesters'?semesters:{}
    })
    render(<Semesters profile={profile}/>)
    await userEvent.click(await screen.findByRole('button',{name:'Save changes'}))
    expect(await screen.findByText('Duplicate subject: Java')).toBeTruthy()
  })

  it('deletes a semester after confirmation',async()=>{
    vi.stubGlobal('confirm',()=>true)
    render(<Semesters profile={profile}/>)
    await userEvent.click(await screen.findByRole('button',{name:'Delete semester'}))
    await vi.waitFor(()=>expect(api).toHaveBeenCalledWith('/semesters/1','DELETE'))
  })
})
