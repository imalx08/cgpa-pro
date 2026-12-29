import {render,screen,cleanup} from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import {describe,it,expect,vi,afterEach} from 'vitest'
import Auth from './Auth.jsx'

afterEach(()=>{cleanup();vi.unstubAllGlobals()})

describe('Forgot password',()=>{
  it('asks only for the email and shows a neutral confirmation',async()=>{
    const f=vi.fn().mockResolvedValue({ok:true,status:204,json:async()=>{throw new Error('no body')}})
    vi.stubGlobal('fetch',f)
    render(<Auth onAuth={()=>{}}/>)
    await userEvent.click(screen.getByRole('button',{name:'Forgot password?'}))
    expect(screen.queryByLabelText(/password/i)).toBeNull()
    await userEvent.type(screen.getByLabelText(/email/i),'a@b.com')
    await userEvent.click(screen.getByRole('button',{name:'Send reset link'}))
    expect(await screen.findByText(/reset link is on its way/i)).toBeTruthy()
    expect(f.mock.calls[0][0]).toMatch(/\/auth\/forgot$/)
    expect(JSON.parse(f.mock.calls[0][1].body)).toEqual({email:'a@b.com'})
  })
})
