import {useEffect,useState} from 'react'
import {createRoot} from 'react-dom/client'
import {HashRouter} from 'react-router-dom'
import App from './App.jsx'
import Auth from './Auth.jsx'
import {API,getToken,saveTokens,clearTokens} from './api.js'
import './styles.css'

const theme=localStorage.getItem('cgpa-theme')||(window.matchMedia&&window.matchMedia('(prefers-color-scheme: light)').matches?'light':'dark')
document.documentElement.dataset.theme=theme

function Root(){
  const [tok,setTok]=useState(getToken())
  const out=()=>{
    const rt=localStorage.getItem('cgpa-refresh')
    if(rt)fetch(API+'/auth/logout',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({refreshToken:rt})}).catch(()=>{})
    clearTokens();setTok(null)
  }
  useEffect(()=>{window.addEventListener('logout',out);return()=>window.removeEventListener('logout',out)},[])
  return tok?<App onLogout={out}/>:<Auth onAuth={d=>{saveTokens(d);setTok(d.accessToken)}}/>
}
createRoot(document.getElementById('root')).render(<HashRouter><Root/></HashRouter>)
