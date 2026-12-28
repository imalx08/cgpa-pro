import {render,screen,cleanup} from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import {describe,it,expect,vi,afterEach} from 'vitest'
import Auth from './Auth.jsx'

afterEach(()=>{cleanup();vi.unstubAllGlobals()})

async function fill(){
  await userEvent.type(screen.getByLabelText(/email/i),'a@b.com')
  await userEvent.type(screen.getByLabelText(/password/i),'secret123')
}

describe('Auth form',()=>{
  it('shows the server error message when login fails',async()=>{
    vi.stubGlobal('fetch',vi.fn().mockResolvedValue({ok:false,json:async()=>({message:'Wrong email or password'})}))
    render(<Auth onAuth={()=>{}}/>)
    await fill()
    await userEvent.click(screen.getByRole('button',{name:'Log in'}))
    expect(await screen.findByText('Wrong email or password')).toBeTruthy()
  })

  it('hands the tokens to onAuth when login succeeds',async()=>{
    const tokens={accessToken:'a',refreshToken:'r',email:'a@b.com'}
    vi.stubGlobal('fetch',vi.fn().mockResolvedValue({ok:true,json:async()=>tokens}))
    const onAuth=vi.fn()
    render(<Auth onAuth={onAuth}/>)
    await fill()
    await userEvent.click(screen.getByRole('button',{name:'Log in'}))
    await vi.waitFor(()=>expect(onAuth).toHaveBeenCalledWith(tokens))
  })

  it('switches to registration and calls the register endpoint',async()=>{
    const fetchMock=vi.fn().mockResolvedValue({ok:true,json:async()=>({accessToken:'a',refreshToken:'r'})})
    vi.stubGlobal('fetch',fetchMock)
    render(<Auth onAuth={()=>{}}/>)
    await userEvent.click(screen.getByRole('button',{name:/create an account/i}))
    await fill()
    await userEvent.click(screen.getByRole('button',{name:'Create account'}))
    await vi.waitFor(()=>expect(fetchMock).toHaveBeenCalled())
    expect(fetchMock.mock.calls[0][0]).toMatch(/\/auth\/register$/)
  })
})
