import { computed, reactive, ref, shallowRef } from 'vue'
import { createBtn, deleteBtn, getBtn, listBtns, listPageOptions, updateBtn, type BtnRow, type PageRow } from '@hk/core'

const emptyBtn = (): BtnRow => ({ btnName: '', perms: '', orderNum: 0, status: '0', remark: '' })
export function useSystemBtns() {
  const loading=shallowRef(false), saving=shallowRef(false), errorMessage=shallowRef(''), total=shallowRef(0), formOpen=shallowRef(false), formTitle=shallowRef('新增按钮')
  const rows=ref<BtnRow[]>([]), formModel=ref<BtnRow>(emptyBtn())
  const pageOptions=ref<PageRow[]>([])
  const query=reactive({pageNum:1,pageSize:10,btnName:'',perms:'',status:''})
  const hasRows=computed(()=>rows.value.length>0)
  async function loadOptions(){const response=await listPageOptions();pageOptions.value=response.data||[]}
  async function fetchBtns(){loading.value=true;errorMessage.value='';try{const r=await listBtns(query);rows.value=r.rows||[];total.value=r.total||0}catch(e){errorMessage.value=e instanceof Error?e.message:'获取按钮列表失败'}finally{loading.value=false}}
  function openCreateForm(){formTitle.value='新增按钮';formModel.value=emptyBtn();formOpen.value=true}
  async function openEditForm(id:string|number){const r=await getBtn(id);formTitle.value='编辑按钮';formModel.value={...emptyBtn(),...r.data};formOpen.value=true}
  async function submitForm(data:BtnRow){saving.value=true;try{data.btnId?await updateBtn(data):await createBtn(data);formOpen.value=false;await fetchBtns()}finally{saving.value=false}}
  async function removeBtn(id:string|number){await deleteBtn(id);await fetchBtns()}
  function resetFilters(){query.pageNum=1;query.btnName='';query.perms='';query.status=''}
  return{loading,saving,errorMessage,total,rows,query,hasRows,formOpen,formTitle,formModel,pageOptions,loadOptions,fetchBtns,openCreateForm,openEditForm,submitForm,removeBtn,resetFilters,closeForm:()=>{formOpen.value=false}}
}
