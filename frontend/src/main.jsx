import {useEffect,useState} from 'react'
import {createRoot} from 'react-dom/client'
import {HashRouter,Routes,Route} from 'react-router-dom'
import App from './App.jsx'
import Auth from './Auth.jsx'
import PublicView from './pages/PublicView.jsx'
import ResetPassword from './pages/ResetPassword.jsx'
import {API,refresh,setAccessToken} from './api.js'
import './styles.css'

const theme=localStorage.getItem('cgpa-theme')||(window.matchMedia&&window.matchMedia('(prefers-color-scheme: light)').matches?'light':'dark')
document.documentElement.dataset.theme=theme
// Older versions kept tokens in localStorage; remove them.
localStorage.removeItem('cgpa-token');localStorage.removeItem('cgpa-refresh')

function Gate(){
  const [state,setState]=useState('loading')
  const out=()=>{fetch(API+'/auth/logout',{method:'POST'}).catch(()=>{});setAccessToken(null);setState('out')}
  useEffect(()=>{refresh().then(ok=>setState(ok?'in':'out'))},[])
  useEffect(()=>{window.addEventListener('logout',out);return()=>window.removeEventListener('logout',out)},[])
  if(state==='loading')return <p className="muted" style={{padding:24}}>Loading…</p>
  return state==='in'?<App onLogout={out}/>:<Auth onAuth={d=>{setAccessToken(d.accessToken);setState('in')}}/>
}

function Root(){
  return <Routes>
    <Route path="/share/:token" element={<PublicView/>}/>
    <Route path="/reset/:token" element={<ResetPassword/>}/>
    <Route path="*" element={<Gate/>}/>
  </Routes>
}
createRoot(document.getElementById('root')).render(<HashRouter><Root/></HashRouter>)
