'use strict';
const {contextBridge,ipcRenderer}=require('electron');
// Fixed, narrow bridge. No filesystem, shell, or generic IPC exposed.
contextBridge.exposeInMainWorld('AndroidJournal',Object.freeze({
 hasOpenRouterKey:()=>ipcRenderer.sendSync('journal:key-present'),
 storeOpenRouterKey:key=>ipcRenderer.sendSync('journal:key-store',key),
 removeOpenRouterKey:()=>ipcRenderer.sendSync('journal:key-remove'),
 requestOpenRouter:(id,body,_token)=>ipcRenderer.invoke('journal:review',id,body),
 requestNews:(id,index)=>ipcRenderer.invoke('journal:news',id,index),
 saveBackup:(json,name)=>ipcRenderer.invoke('journal:backup',json,name),
 saveExport:(bytes,name,type)=>ipcRenderer.invoke('journal:export',bytes,name,type)
}));
