import {useEffect,useState} from 'react'
import {BarChart,Bar,XAxis,YAxis,Tooltip,ResponsiveContainer,Cell} from 'recharts'
import {api} from '../api.js'
import {SCALES,DEF,f} from '../scales.js'
const sub=(name,code,credits,grade)=>({name,code,credits,grade})

export default function Calculator({profile}){
  const scale=profile.grades,grades=Object.keys(scale),max=Math.max(...Object.values(scale)),gp=x=>scale[x.grade]??0
  const [s,setS]=useState({prevCgpa:0,prevCredits:0,target:profile.target??8.5,remaining:60,
    subjects:[sub('','',4,grades[1]),sub('','',4,grades[1]),sub('','',3,grades[1])]})
  const [res,setRes]=useState(null),[msg,setMsg]=useState('')
  const set=(k,v)=>setS(p=>({...p,[k]:v}))
  const edit=(i,k,v)=>setS(p=>({...p,subjects:p.subjects.map((x,j)=>j===i?{...x,[k]:v}:x)}))
  const fromHistory=()=>api('/summary').then(d=>setS(p=>({...p,prevCgpa:+d.cgpa.toFixed(2),prevCredits:d.credits}))).catch(()=>{})
  useEffect(()=>{fromHistory()},[])
  useEffect(()=>{
    const t=setTimeout(()=>api('/analyze','POST',{prevCgpa:+s.prevCgpa,prevCredits:+s.prevCredits,targetCgpa:+s.target,
      remainingCredits:+s.remaining,minGp:Math.min(...Object.values(scale).filter(v=>v>0)),maxGp:max,countFailed:profile.countFailedCredits??true,passGp:profile.passPoints??1,
      subjects:s.subjects.map(x=>({name:x.name,code:x.code,credits:+x.credits||0,gp:gp(x)}))}).then(setRes).catch(()=>{}),250)
    return ()=>clearTimeout(t)
  },[s])
  const save=async()=>{
    const name=prompt('Semester name (e.g. Sem 3)');if(!name)return
    try{
      await api('/semesters','POST',{name,subjects:s.subjects.map((x,i)=>({name:x.name||`Subject ${i+1}`,code:x.code||'',credits:+x.credits||0,grade:x.grade}))})
      setMsg('Saved to Semesters ✓ (saved semesters count toward your history)')
    }catch(e){setMsg(e.message)}
  }
  const order=[...new Set(Object.values(scale))].sort((x,y)=>x-y)
  const totalCr=(+s.prevCredits||0)+s.subjects.reduce((t,x)=>t+(+x.credits||0),0)
  const wins=s.subjects.map(x=>{const up=order.find(v=>v>gp(x));if(up===undefined||!totalCr)return null
    return{n:x.name||'Unnamed subject',from:x.grade,to:grades.find(g=>scale[g]===up),d:(+x.credits||0)*(up-gp(x))/totalCr}}).filter(Boolean).sort((x,y)=>y.d-x.d).slice(0,3)
  return <>
    <div className="top"><h1>Calculator</h1><button onClick={fromHistory}>Use my saved history</button></div>
    <section className="hero">
      <div><small>Updated CGPA</small><div className="big">{f(res?.cgpa)}</div>
        <div className="bar"><i style={{width:`${res?.progress||0}%`}}/></div>
        <small>{f(res?.progress,0)}% of the way to {s.target}</small>
        {res&&res.cgpa>=max-0.005&&<div className="badge">Perfect {max} 🎉</div>}</div>
      <div className="stats">
        <div><small>SGPA</small><b>{f(res?.sgpa)}</b></div><div><small>Credits</small><b>{res?.totalCredits??'–'}</b></div>
        <div><small>Predicted final</small><b>{f(res?.predictedFinal)}</b></div><div><small>Max possible</small><b>{f(res?.perfectCgpa)}</b></div>
      </div>
    </section>
    <div className="grid">
      <section className="card"><h2>Previous record</h2>
        <p className="muted" style={{margin:'0 0 10px',fontSize:'.85rem'}}>Set completed credits to 0 to see the CGPA of just this semester.</p>
        <div className="fields">
          {[['prevCgpa','Previous CGPA'],['prevCredits','Completed credits'],['target','Target CGPA'],['remaining','Credits left after this sem']]
            .map(([k,l])=><label key={k}>{l}<input type="number" step="any" value={s[k]} onChange={e=>set(k,e.target.value)}/></label>)}
        </div></section>
      <section className="card"><h2>Prediction</h2>
        <p>To hit <b>{s.target}</b> you need an average SGPA of <b className={res&&!res.achievable?'bad':'good'}>{f(res?.requiredSgpa)}</b> over the remaining credits{res&&!res.achievable&&` (not reachable: even ${grades[0]} in everything only reaches ${f(res.perfectCgpa)})`}.</p>
        <div className="stats"><div><small>Best case</small><b>{f(res?.bestCase)}</b></div><div><small>Worst case</small><b>{f(res?.worstCase)}</b></div></div></section>
    </div>
    <section className="card"><h2>Current semester</h2>
      <div className="row head"><span>Subject</span><span>Code</span><span>Credits</span><span>Grade</span><span>Points</span><span/></div>
      {s.subjects.map((x,i)=><div className="row" key={i}>
        <input value={x.name} onChange={e=>edit(i,'name',e.target.value)} placeholder="Subject"/>
        <input value={x.code} onChange={e=>edit(i,'code',e.target.value)} placeholder="Code"/>
        <input type="number" min="0" step="0.5" value={x.credits} onChange={e=>edit(i,'credits',e.target.value)}/>
        <select value={x.grade} onChange={e=>edit(i,'grade',e.target.value)}>{grades.map(g=><option key={g}>{g}</option>)}</select>
        <span className="pt">{gp(x)}</span>
        <button className="x" onClick={()=>set('subjects',s.subjects.filter((_,j)=>j!==i))}>×</button></div>)}
      <div className="actions">
        <button onClick={()=>set('subjects',[...s.subjects,sub('','',3,grades[1])])}>Add subject</button>
        <button onClick={()=>set('subjects',s.subjects.map(x=>({...x,grade:grades[0]})))}>All {grades[0]} (perfect {max})</button>
        <button className="p" onClick={save}>Save as semester</button></div>
      <div style={{height:200}}><ResponsiveContainer><BarChart data={s.subjects.map(x=>({n:x.name||'—',p:gp(x)}))}>
        <XAxis dataKey="n" stroke="#8b93b3"/><YAxis domain={[0,max]} stroke="#8b93b3"/><Tooltip/>
        <Bar dataKey="p" radius={[8,8,0,0]}>{s.subjects.map((x,i)=><Cell key={i} fill={gp(x)>=9?'#34d399':gp(x)>=7?'#818cf8':'#f87171'}/>)}</Bar></BarChart></ResponsiveContainer></div>
    </section>
    {wins.length>0&&<section className="card"><h2>Quick wins</h2>
      {wins.map((w,i)=><p key={i} style={{margin:'6px 0'}}>Raise <b>{w.n}</b> from {w.from} to {w.to}: CGPA <b className="good">+{f(w.d)}</b></p>)}</section>}
    {msg&&<div className="ok">{msg}</div>}
  </>
}
