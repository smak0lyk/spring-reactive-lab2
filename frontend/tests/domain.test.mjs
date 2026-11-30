import test from 'node:test'
import assert from 'node:assert/strict'
import { createDemoRepository } from '../src/services/demo.mjs'
import { validate, filterRequests, seedData } from '../src/domain.mjs'
const storage=()=>{const map=new Map();return {getItem:key=>map.get(key)||null,setItem:(key,value)=>map.set(key,value)}}
const request=()=>({...seedData().requests[0],id:undefined})
test('filters requests by state and category together',()=>{const d=seedData();assert.equal(filterRequests(d.requests,{status:'PLANNED',category:2}).length,1)})
test('searches by resident name, address and brigade',()=>{const d=seedData();assert.equal(filterRequests(d.requests,{q:'Ковальчук'},d.clients,d.categories).length,1);assert.equal(filterRequests(d.requests,{q:'електрики'},d.clients,d.categories).length,1)})
test('requires brigade for a planned request',()=>{const r={...request(),status:'PLANNED',brigade:''};assert.match(validate('requests',r),/бригаду/);r.brigade='Бригада №1';assert.equal(validate('requests',r),'')})
test('requires work scale, address and time',()=>{for(const field of ['address','desiredAt','workScope'])assert.notEqual(validate('requests',{...request(),[field]:''}),'')})
test('creates unique IDs and persists after repository re-creation',async()=>{const s=storage(),a=createDemoRepository(s);const x=await a.save('clients',{firstName:'Назар',lastName:'Шульженко',age:0});const y=await a.save('clients',{firstName:'Іван',lastName:'Тест',age:0});assert.notEqual(x.id,y.id);assert.equal((await createDemoRepository(s).list('clients')).length,6)})
test('updates a request and retains it in the work plan',async()=>{const repo=createDemoRepository(storage());const saved=await repo.save('requests',{...seedData().requests[0],status:'PLANNED',brigade:'Бригада №4'});assert.equal(saved.status,'PLANNED');assert.equal((await repo.list('requests')).find(r=>r.id===saved.id).brigade,'Бригада №4')})
test('does not delete a resident with linked requests',async()=>{const repo=createDemoRepository(storage());await assert.rejects(repo.remove('clients',1),e=>e.status===409);assert.equal((await repo.list('clients')).length,4)})
test('does not delete a work type with linked requests',async()=>{const repo=createDemoRepository(storage());await assert.rejects(repo.remove('categories',1),e=>e.status===409)})
test('deletes requests and then releases their related records',async()=>{const repo=createDemoRepository(storage());await repo.remove('requests',104);await repo.remove('clients',1);assert.ok(!(await repo.list('clients')).some(c=>c.id===1))})
test('rejects request references that do not exist',async()=>{const repo=createDemoRepository(storage());await assert.rejects(repo.save('requests',{...request(),clientId:999}),e=>e.status===409)})
test('returns 404 when an edited or removed record is missing',async()=>{const repo=createDemoRepository(storage());await assert.rejects(repo.save('categories',{id:999,name:'Test'}),e=>e.status===404);await assert.rejects(repo.remove('categories',999),e=>e.status===404)})
test('corrupt browser data is replaced with a valid demo seed',async()=>{const s=storage();s.setItem('dimservice-data-v1','bad JSON');const repo=createDemoRepository(s);assert.equal((await repo.list('requests')).length,4)})
