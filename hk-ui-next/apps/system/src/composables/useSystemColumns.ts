import { computed, reactive, ref, shallowRef } from 'vue'
import { createColumn, deleteColumn, getColumn, listColumns, updateColumn, type ColumnRow } from '@hk/core'

const emptyColumn = (): ColumnRow => ({ columnCode: '', columnName: '', orderNum: 0, status: '0', remark: '' })
export function useSystemColumns() {
  const loading=shallowRef(false), saving=shallowRef(false), errorMessage=shallowRef(''), total=shallowRef(0), formOpen=shallowRef(false), formTitle=shallowRef('新增列')
  const rows=ref<ColumnRow[]>([]), formModel=ref<ColumnRow>(emptyColumn())
  const query=reactive({pageNum:1,pageSize:10,columnCode:'',columnName:'',status:''})
  const hasRows=computed(()=>rows.value.length>0)
  async function fetchColumns(){loading.value=true;errorMessage.value='';try{const r=await listColumns(query);rows.value=r.rows||[];total.value=r.total||0}catch(e){errorMessage.value=e instanceof Error?e.message:'获取列列表失败'}finally{loading.value=false}}
  function openCreateForm(){formTitle.value='新增列';formModel.value=emptyColumn();formOpen.value=true}
  async function openEditForm(id:string|number){const r=await getColumn(id);formTitle.value='编辑列';formModel.value={...emptyColumn(),...r.data};formOpen.value=true}
  async function submitForm(data:ColumnRow){saving.value=true;try{data.columnId?await updateColumn(data):await createColumn(data);formOpen.value=false;await fetchColumns()}finally{saving.value=false}}
  async function removeColumn(id:string|number){await deleteColumn(id);await fetchColumns()}
  function resetFilters(){query.pageNum=1;query.columnCode='';query.columnName='';query.status=''}
  return{loading,saving,errorMessage,total,rows,query,hasRows,formOpen,formTitle,formModel,fetchColumns,openCreateForm,openEditForm,submitForm,removeColumn,resetFilters,closeForm:()=>{formOpen.value=false}}
}
