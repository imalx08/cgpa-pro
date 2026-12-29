import {render,screen,cleanup} from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import {describe,it,expect,vi,afterEach} from 'vitest'
import Backlogs from './Backlogs.jsx'
import {api} from '../api.js'

vi.mock('../api.js',()=>({api:vi.fn()}))

const profile={grades:{O:10,'A+':9,A:8,B:6,F:0},backlogRule:'replace',passPoints:1}
const failed=[{id:5,semesterId:1,semesterName:'Sem 1',name:'Java',code:'C1',credits:4,grade:'F',gp:0}]
const pending=[{id:1,subject:'Java',code:'C1',credits:4,attempts:1,status:'pending',failGp:0,clearedGrade:null,clearedGp:0,subjectId:5}]

function serve({backlogs,subjects}){
  api.mockImplementation(async path=>{
    if(path==='/backlogs')return backlogs
    if(path.startsWith('/subjects'))return subjects
    if(path==='/summary')return {cgpa:8,credits:20}
    return {}
  })
}
afterEach(()=>{cleanup();vi.clearAllMocks()})

describe('Backlogs',()=>{
  it('offers failed subjects and links the backlog to the subject',async()=>{
    serve({backlogs:[],subjects:failed})
    render(<Backlogs profile={profile}/>)
    await userEvent.click(await screen.findByRole('button',{name:'Track as backlog'}))
    await vi.waitFor(()=>expect(api).toHaveBeenCalledWith('/backlogs','POST',
      expect.objectContaining({subject:'Java',subjectId:5,failGp:0,credits:4})))
  })

  it('marks a backlog cleared through the server so the grade is updated',async()=>{
    serve({backlogs:pending,subjects:[]})
    render(<Backlogs profile={profile}/>)
    await userEvent.click(await screen.findByRole('button',{name:/Mark cleared/}))
    await vi.waitFor(()=>expect(api).toHaveBeenCalledWith('/backlogs/1/clear','POST',{grade:'A+'}))
    expect(await screen.findByText(/Java cleared with A\+/)).toBeTruthy()
  })

  it('does not offer a subject that is already tracked',async()=>{
    serve({backlogs:pending,subjects:failed})
    render(<Backlogs profile={profile}/>)
    await screen.findByRole('button',{name:/Mark cleared/})
    expect(screen.queryByText('Track as backlog')).toBeNull()
  })
})
