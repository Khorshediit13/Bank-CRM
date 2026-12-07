import {readdirSync,readFileSync} from 'node:fs';
import {resolve,dirname} from 'node:path';
import {pathToFileURL} from 'node:url';
globalThis.document={querySelector:()=>({}),body:{dataset:{}}};
const root=resolve('src/main/resources/static');
let count=0;
async function walk(dir){
 for(const e of readdirSync(dir,{withFileTypes:true})){
  const path=resolve(dir,e.name);
  if(e.isDirectory()){await walk(path);continue;}
  if(e.name.endsWith('.js')&&e.name!=='boot.js'){
   await import(pathToFileURL(path));count++;
  }
  if(e.name.endsWith('.html'))for(const m of readFileSync(path,'utf8').matchAll(/(?:src|href)="(\/[^"#]+)"/g))readFileSync(resolve(root,'.'+m[1]));
 }
}
await walk(root);
console.log(`Loaded ${count} ES modules; imports and HTML asset paths resolved.`);
