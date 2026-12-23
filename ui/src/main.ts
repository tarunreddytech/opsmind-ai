import {Component, signal, provideZonelessChangeDetection} from '@angular/core';
import {bootstrapApplication} from '@angular/platform-browser';
import {FormsModule} from '@angular/forms';
type Incident = {id:number;service:string;error:string;status:string};
@Component({selector:'app-root',imports:[FormsModule],template:`
<main><h1>OpsMind AI</h1><p>Incident management · synthetic data only</p>
<form (ngSubmit)="create()"><input name="service" [(ngModel)]="service" placeholder="Service" required><input name="error" [(ngModel)]="error" placeholder="Error" required><button>Create incident</button></form>
<p role="status">{{message()}}</p><button (click)="load()">Refresh</button>
@for (i of incidents(); track i.id) {<article><h2>#{{i.id}} {{i.service}}</h2><p>{{i.error}}</p><strong>{{i.status}}</strong>
@if(i.status !== 'RESOLVED'){<button (click)="advance(i)">Advance status</button>} <button (click)="analyze(i)">Suggest checks</button></article>}
</main>`,styles:[`main{max-width:850px;margin:40px auto;padding:20px;font:16px system-ui;color:#17324a}article{border:1px solid #ccd5df;padding:16px;margin:12px 0;border-radius:8px}input,button{padding:10px;margin:5px;border:1px solid #aab7c5;border-radius:5px}button{background:#17324a;color:white;cursor:pointer}`]})
class App {
 service='';error='';incidents=signal<Incident[]>([]);message=signal('');
 constructor(){void this.load();}
 async request(path:string,method='GET',body?:unknown){const r=await fetch('/api/incidents'+path,{method,headers:{'Content-Type':'application/json'},body:body===undefined?undefined:JSON.stringify(body)});if(!r.ok)throw Error('Request failed: '+r.status);return r.json();}
 async load(){try{this.incidents.set(await this.request(''));}catch(e){this.message.set(String(e));}}
 async create(){try{await this.request('','POST',{service:this.service,error:this.error});this.service='';this.error='';this.message.set('Incident created');await this.load();}catch(e){this.message.set(String(e));}}
 async advance(i:Incident){try{await this.request('/'+i.id+'/status','PATCH',{status:i.status==='CREATED'?'IN_PROGRESS':'RESOLVED'});await this.load();}catch(e){this.message.set(String(e));}}
 async analyze(i:Incident){try{const r=await this.request('/'+i.id+'/analysis','POST');this.message.set(r.recommendation);}catch(e){this.message.set(String(e));}}
}
bootstrapApplication(App,{providers:[provideZonelessChangeDetection()]});
