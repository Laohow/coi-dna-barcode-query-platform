<script setup>
import { onMounted, ref } from 'vue'

const API_BASE = '/api'

const statistics = ref(null)
const records = ref([])
const selectedSpecimen = ref(null)
const keyword = ref('')
const loading = ref(false)
const errorMessage = ref('')
const searching = ref(false)
const page = ref(1)
const size = ref(10)
const totalPages = ref(1)
const totalElements = ref(0)

async function requestJson(url) {
  const response = await fetch(url)
  if (!response.ok) {
    throw new Error(`请求失败：HTTP ${response.status}`)
  }
  return response.json()
}

function showError(error) {
  console.error(error)
  errorMessage.value = error instanceof Error ? error.message : '发生未知错误'
}

async function loadStatistics() {
  try {
    statistics.value = await requestJson(`${API_BASE}/statistics/summary`)
  } catch (error) {
    showError(error)
  }
}

async function loadSpecimens(targetPage = 1) {
  loading.value = true
  errorMessage.value = ''
  try {
    const data = await requestJson(
      `${API_BASE}/specimens?page=${targetPage}&size=${size.value}`,
    )
    page.value = data.page
    totalPages.value = data.totalPages
    totalElements.value = data.totalElements
    records.value = data.records
    searching.value = false
  } catch (error) {
    showError(error)
  } finally {
    loading.value = false
  }
}

async function searchSpecimens() {
  const value = keyword.value.trim()
  if (!value) {
    await loadSpecimens(1)
    return
  }

  loading.value = true
  errorMessage.value = ''
  try {
    records.value = await requestJson(
      `${API_BASE}/species/search?keyword=${encodeURIComponent(value)}`,
    )
    searching.value = true
    totalElements.value = records.value.length
  } catch (error) {
    showError(error)
  } finally {
    loading.value = false
  }
}

async function showDetail(processId) {
  errorMessage.value = ''
  try {
    selectedSpecimen.value = await requestJson(
      `${API_BASE}/specimens/${encodeURIComponent(processId)}`,
    )
  } catch (error) {
    showError(error)
  }
}

async function resetSearch() {
  keyword.value = ''
  selectedSpecimen.value = null
  await loadSpecimens(1)
}

onMounted(async () => {
  await Promise.all([loadStatistics(), loadSpecimens(1)])
})
</script>

<template>
  <div class="app-shell">
    <header class="hero">
      <div>
        <p class="eyebrow">COI DATABASE · EARLY VERSION</p>
        <h1>海洋鱼类 COI 条形码数据库</h1>
        <p class="subtitle">项目初期查询页面，用于浏览和检索已入库的 BOLD 样本数据。</p>
      </div>
      <span class="version-badge">初期查询版</span>
    </header>

    <main>
      <section v-if="statistics" class="statistics-grid">
        <article>
          <span>样本记录</span>
          <strong>{{ statistics.specimenCount }}</strong>
        </article>
        <article>
          <span>物种数量</span>
          <strong>{{ statistics.speciesCount }}</strong>
        </article>
        <article>
          <span>属数量</span>
          <strong>{{ statistics.genusCount }}</strong>
        </article>
        <article>
          <span>科数量</span>
          <strong>{{ statistics.familyCount }}</strong>
        </article>
      </section>

      <section class="panel">
        <div class="panel-header">
          <div>
            <p class="eyebrow">REFERENCE DATA</p>
            <h2>样本搜索与查询</h2>
          </div>
          <div class="search-box">
            <input
              v-model="keyword"
              type="text"
              placeholder="输入物种、属、科或 Process ID"
              @keyup.enter="searchSpecimens"
            >
            <button class="primary" @click="searchSpecimens">搜索</button>
            <button class="secondary" @click="resetSearch">重置</button>
          </div>
        </div>

        <p v-if="errorMessage" class="error-message">{{ errorMessage }}</p>
        <p class="record-count">
          {{ searching ? `搜索到 ${records.length} 条结果` : `共 ${totalElements} 条记录` }}
        </p>

        <div class="table-wrapper">
          <table>
            <thead>
              <tr>
                <th>Process ID</th>
                <th>物种</th>
                <th>属</th>
                <th>科</th>
                <th>标记</th>
                <th>长度</th>
                <th>国家/地区</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="loading">
                <td colspan="8" class="empty">正在读取数据……</td>
              </tr>
              <tr v-for="record in records" v-else :key="record.processId">
                <td class="process-id">{{ record.processId }}</td>
                <td><em>{{ record.species || '未鉴定' }}</em></td>
                <td>{{ record.genus || '—' }}</td>
                <td>{{ record.family || '—' }}</td>
                <td><span class="marker">{{ record.markerCode }}</span></td>
                <td>{{ record.sequenceLength }} bp</td>
                <td>
                  {{ record.country || '—' }}
                  <span v-if="record.province"> · {{ record.province }}</span>
                </td>
                <td>
                  <button class="detail" @click="showDetail(record.processId)">查看</button>
                </td>
              </tr>
              <tr v-if="!loading && records.length === 0">
                <td colspan="8" class="empty">没有找到符合条件的数据</td>
              </tr>
            </tbody>
          </table>
        </div>

        <div v-if="!searching" class="pagination">
          <button :disabled="page <= 1" @click="loadSpecimens(page - 1)">上一页</button>
          <span>第 {{ page }} / {{ totalPages }} 页</span>
          <button :disabled="page >= totalPages" @click="loadSpecimens(page + 1)">下一页</button>
        </div>
      </section>

      <section v-if="selectedSpecimen" class="panel detail-panel">
        <div class="panel-header">
          <div>
            <p class="eyebrow">SPECIMEN DETAIL</p>
            <h2>{{ selectedSpecimen.processId }}</h2>
          </div>
          <button class="secondary" @click="selectedSpecimen = null">关闭</button>
        </div>
        <div class="detail-grid">
          <div><span>物种</span><strong>{{ selectedSpecimen.species || '未鉴定' }}</strong></div>
          <div><span>属</span><strong>{{ selectedSpecimen.genus || '—' }}</strong></div>
          <div><span>科</span><strong>{{ selectedSpecimen.family || '—' }}</strong></div>
          <div><span>样本编号</span><strong>{{ selectedSpecimen.sampleId || '—' }}</strong></div>
          <div><span>采集地区</span><strong>{{ selectedSpecimen.country || '—' }} · {{ selectedSpecimen.province || '—' }}</strong></div>
          <div><span>序列长度</span><strong>{{ selectedSpecimen.rawSequenceLength }} bp</strong></div>
        </div>
      </section>
    </main>
  </div>
</template>

<style scoped>
:global(*) { box-sizing: border-box; }
:global(body) {
  margin: 0;
  min-width: 320px;
  min-height: 100vh;
  color: #193b36;
  background: #f3f8f6;
  font-family: Inter, "Microsoft YaHei", system-ui, sans-serif;
}
:global(button), :global(input) { font: inherit; }
.app-shell { width: min(1420px, calc(100% - 40px)); margin: 0 auto; padding: 44px 0 80px; }
.hero { display: flex; justify-content: space-between; gap: 24px; margin-bottom: 30px; }
.eyebrow { margin: 0 0 8px; color: #16866a; font-size: 12px; font-weight: 800; letter-spacing: .16em; }
h1 { margin: 0; color: #123e37; font-size: clamp(34px, 5vw, 58px); }
h2 { margin: 0; }
.subtitle { margin: 16px 0 0; color: #627b76; }
.version-badge { align-self: flex-start; padding: 11px 18px; border: 1px solid #b9dbd0; border-radius: 999px; background: white; color: #18745f; font-weight: 700; }
.statistics-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 14px; margin-bottom: 22px; }
.statistics-grid article, .panel { border: 1px solid #d3e5df; background: white; box-shadow: 0 16px 42px rgba(31, 75, 65, .06); }
.statistics-grid article { padding: 23px; border-radius: 18px; }
.statistics-grid span { display: block; margin-bottom: 10px; color: #728883; }
.statistics-grid strong { color: #174f45; font-size: 30px; }
.panel { margin-bottom: 22px; padding: 28px; border-radius: 22px; }
.panel-header { display: flex; align-items: center; justify-content: space-between; gap: 20px; margin-bottom: 22px; }
.search-box { display: flex; gap: 10px; }
.search-box input { width: min(370px, 42vw); padding: 11px 14px; border: 1px solid #c7ddd6; border-radius: 10px; outline: none; }
button { cursor: pointer; padding: 9px 15px; border-radius: 10px; }
.primary { border: 1px solid #177e65; background: #177e65; color: white; }
.secondary, .pagination button { border: 1px solid #c6dad4; background: white; color: #315f56; }
.record-count { color: #738782; font-size: 13px; }
.table-wrapper { overflow-x: auto; }
table { width: 100%; border-collapse: collapse; }
th { padding: 13px 12px; background: #eff6f3; color: #607a74; text-align: left; white-space: nowrap; }
td { padding: 14px 12px; border-bottom: 1px solid #e6efec; color: #395d56; }
.process-id { color: #148066; font-weight: 700; }
.marker { padding: 4px 9px; border-radius: 999px; background: #e1f4ed; color: #14745e; font-weight: 700; }
.detail { border: 1px solid #add4c8; background: #ecf8f4; color: #176e5b; }
.empty { padding: 40px; text-align: center; }
.pagination { display: flex; align-items: center; justify-content: center; gap: 18px; margin-top: 22px; }
.pagination button:disabled { cursor: not-allowed; opacity: .45; }
.error-message { padding: 12px; border-radius: 10px; background: #fff0f0; color: #ad3333; }
.detail-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 14px; }
.detail-grid div { padding: 16px; border-radius: 12px; background: #f1f7f4; }
.detail-grid span, .detail-grid strong { display: block; }
.detail-grid span { margin-bottom: 8px; color: #758984; font-size: 12px; }
@media (max-width: 800px) {
  .hero, .panel-header, .search-box { flex-direction: column; align-items: stretch; }
  .statistics-grid, .detail-grid { grid-template-columns: 1fr; }
  .search-box input { width: 100%; }
}
</style>
