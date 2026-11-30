const assert = require('node:assert/strict')
const axios = require('axios')
const baseURL = process.env.API_URL || 'http://localhost:8080/api'
const client = axios.create({ baseURL, proxy:false, auth:{username:'1111',password:'1111'}, validateStatus:()=>true, timeout:10000 })
let checks=[]
function check(name,response,status){assert.equal(response.status,status,name+': '+JSON.stringify(response.data));checks.push({name,status})}
;(async()=>{
 check('Anonymous API requires authentication',await axios.get(baseURL+'/me',{proxy:false,validateStatus:()=>true}),401)
 const me=await client.get('/me');check('Axios authenticates against PostgreSQL',me,200);assert.equal(me.data.username,'1111')
 check('Wrong password rejected',await client.get('/me',{auth:{username:'1111',password:'wrong'}}),401)
 const c=await client.post('/clients',{firstName:'Тест',lastName:'ЖКП',age:0});check('Create resident',c,201)
 const k=await client.post('/categories',{name:'Перевірка сантехніки'});check('Create work type',k,201)
 const data={clientId:c.data.id,categoryId:k.data.id,address:'вул. Тестова, 6',workScope:'Кілька приміщень',desiredAt:'2026-12-05T10:30:00',description:'Перевірка роботи клієнта Vue',brigade:'',status:'NEW'}
 const r=await client.post('/requests',data);check('Create housing request',r,201);assert.equal(r.data.address,data.address)
 check('Cannot plan without a brigade',await client.put('/requests/'+r.data.id,{...data,status:'PLANNED'}),400)
 const updated=await client.put('/requests/'+r.data.id,{...data,status:'PLANNED',brigade:'Бригада №6'});check('Assign brigade and plan request',updated,200)
 const saved=await client.get('/requests/'+r.data.id);check('Read planned request',saved,200);assert.equal(saved.data.status,'PLANNED');assert.equal(saved.data.brigade,'Бригада №6');assert.equal(saved.data.workScope,data.workScope)
 check('Resident foreign key is protected',await client.delete('/clients/'+c.data.id),409)
 check('Work type foreign key is protected',await client.delete('/categories/'+k.data.id),409)
 check('Complete planned work',await client.put('/requests/'+r.data.id,{...updated.data,status:'DONE'}),200)
 check('Delete request',await client.delete('/requests/'+r.data.id),204)
 check('Deleted request returns 404',await client.get('/requests/'+r.data.id),404)
 check('Delete resident',await client.delete('/clients/'+c.data.id),204)
 check('Delete work type',await client.delete('/categories/'+k.data.id),204)
 console.log(JSON.stringify({baseURL,passed:checks.length,checks},null,2))
})().catch(error=>{console.error(error.message);process.exitCode=1})
