import {useState} from 'react'
import {API} from './api.js'

export default function Auth({onAuth}){
  const [mode,setMode]=useState('login'),[email,setEmail]=useState(''),[password,setPassword]=useState('')
  const [err,setErr]=useState(''),[busy,setBusy]=useState(false)
  const submit=async e=>{
    e.preventDefault();setBusy(true);setErr('')
    try{
      const r=await fetch(`${API}/auth/${mode}`,{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({email,password})})
      const d=await r.json().catch(()=>({}))
      if(!r.ok)setErr(d.message||'Something went wrong');else onAuth(d.token)
    }catch{setErr('Backend not reachable at '+API)}
    setBusy(false)
  }
  return <main className="auth"><form className="card" onSubmit={submit}>
    <h1>CGPA<span>Pro</span></h1>
    <p className="muted">{mode==='login'?'Log in to see your semesters.':'Create an account to save your semesters.'}</p>
    <label>Email<input type="email" required value={email} onChange={e=>setEmail(e.target.value)}/></label>
    <label>Password<input type="password" required minLength={6} value={password} onChange={e=>setPassword(e.target.value)}/></label>
    {err&&<div className="err">{err}</div>}
    <button className="p" disabled={busy}>{mode==='login'?'Log in':'Create account'}</button>
    <button type="button" onClick={()=>{setMode(mode==='login'?'register':'login');setErr('')}}>
      {mode==='login'?'New here? Create an account':'Have an account? Log in'}</button>
  </form></main>
}
