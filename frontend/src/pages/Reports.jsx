import {useEffect,useState} from 'react'
import jsPDF from 'jspdf'
import autoTable from 'jspdf-autotable'
import {api} from '../api.js'
import {f} from '../scales.js'

const dl=(name,text,type)=>{const a=document.createElement('a');a.href=URL.createObjectURL(new Blob([text],{type}));a.download=name;a.click();URL.revokeObjectURL(a.href)}
const q=v=>`"${String(v??'').replace(/"/g,'""')}"`

export default function Reports({profile}){
  const [sum,setSum]=useState(null),[sems,setSems]=useState([])
  useEffect(()=>{api('/summary').then(setSum).catch(()=>{});api('/semesters').then(setSems).catch(()=>{})},[])
  if(!sum)return null
  const who=profile.name||profile.email

  const pdf=()=>{
    const d=new jsPDF();d.setFontSize(18);d.text('Academic Performance Report',14,18)
    d.setFontSize(10);d.text(`${who} - ${[profile.degree,profile.branch].filter(Boolean).join(', ')}`,14,26)
    d.text(`Generated ${new Date().toLocaleDateString()}   CGPA ${f(sum.cgpa)}   Credits ${sum.credits}`,14,32)
    autoTable(d,{startY:38,head:[['Semester','SGPA','Credits','Cumulative CGPA']],body:sum.semesters.map(r=>[r.name,f(r.sgpa),r.credits,f(r.cgpa)])})
    sems.forEach(s=>autoTable(d,{startY:d.lastAutoTable.finalY+10,head:[[s.name,'Code','Credits','Grade','Points']],
      body:s.subjects.map(x=>[x.name,x.code,x.credits,x.grade,x.gp])}))
    d.save('academic-report.pdf')
  }
  const csv=()=>{
    const rows=['Semester,Subject,Code,Credits,Grade,Grade points,Semester SGPA']
    sems.forEach(s=>{const r=sum.semesters.find(x=>x.id===s.id)
      s.subjects.forEach(x=>rows.push([q(s.name),q(x.name),q(x.code),x.credits,q(x.grade),x.gp,r?f(r.sgpa):''].join(',')))})
    dl('academic-history.csv','\ufeff'+rows.join('\n'),'text/csv')
  }
  return <>
    <div className="top"><h1>Reports</h1></div>
    <section className="card"><h2>Download</h2>
      <div className="actions">
        <button className="p" onClick={pdf} disabled={!sems.length}>PDF report</button>
        <button onClick={csv} disabled={!sems.length}>CSV (Excel)</button>
        <button onClick={()=>dl('cgpa-backup.json',JSON.stringify({profile,semesters:sems},null,2),'application/json')}>Backup (JSON)</button>
        <button onClick={()=>window.print()}>Print</button></div>
      <p className="muted">PDF includes your semester summary and every subject table. CSV opens directly in Excel.</p></section>
    <section className="card"><h2>Summary</h2>
      <p>CGPA <b>{f(sum.cgpa)}</b> over <b>{sum.credits}</b> credits</p>
      <table className="tbl"><thead><tr><th>Semester</th><th>SGPA</th><th>Credits</th><th>CGPA so far</th></tr></thead>
        <tbody>{sum.semesters.map(r=><tr key={r.id}><td>{r.name}</td><td>{f(r.sgpa)}</td><td>{r.credits}</td><td>{f(r.cgpa)}</td></tr>)}</tbody></table>
      {!sum.semesters.length&&<p className="muted">Nothing to report yet. Add a semester first.</p>}</section>
  </>
}
