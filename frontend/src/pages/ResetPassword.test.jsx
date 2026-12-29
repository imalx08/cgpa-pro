import {render,screen,cleanup} from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import {MemoryRouter,Routes,Route} from 'react-router-dom'
import {describe,it,expect,vi,afterEach} from 'vitest'
import ResetPassword from './ResetPassword.jsx'

afterEach(()=>{cleanup();vi.unstubAllGlobals()})
const page=()=>render(<MemoryRouter initialEntries={['/reset/abc123']}><Routes><Route path="/reset/:token" element={<ResetPassword/>}/></Routes></MemoryRouter>)

describe('ResetPassword',()=>{
  it('refuses mismatched passwords without calling the server',async()=>{
    const f=vi.fn();vi.stubGlobal('fetch',f)
    page()
    await userEvent.type(screen.getByLabelText('New password'),'secret123')
    await userEvent.type(screen.getByLabelText('Repeat password'),'secret124')
    await userEvent.click(screen.getByRole('button',{name:'Set new password'}))
    expect(await screen.findByText('Passwords do not match')).toBeTruthy()
    expect(f).not.toHaveBeenCalled()
  })

  it('sends the token from the link with the new password',async()=>{
    const f=vi.fn().mockResolvedValue({ok:true})
    vi.stubGlobal('fetch',f)
    page()
    await userEvent.type(screen.getByLabelText('New password'),'secret123')
    await userEvent.type(screen.getByLabelText('Repeat password'),'secret123')
    await userEvent.click(screen.getByRole('button',{name:'Set new password'}))
    expect(await screen.findByText(/password has been changed/i)).toBeTruthy()
    expect(JSON.parse(f.mock.calls[0][1].body)).toEqual({token:'abc123',newPassword:'secret123'})
  })

  it('shows the server message for an expired link',async()=>{
    vi.stubGlobal('fetch',vi.fn().mockResolvedValue({ok:false,json:async()=>({message:'This reset link is invalid or has expired'})}))
    page()
    await userEvent.type(screen.getByLabelText('New password'),'secret123')
    await userEvent.type(screen.getByLabelText('Repeat password'),'secret123')
    await userEvent.click(screen.getByRole('button',{name:'Set new password'}))
    expect(await screen.findByText(/invalid or has expired/)).toBeTruthy()
  })
})
