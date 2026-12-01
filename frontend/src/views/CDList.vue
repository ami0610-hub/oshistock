
<script>
import api from '../services/api'

export default {
  name: 'CDList',

  data() {
  return {
    cds: [],
    allCds: [],
    searchKeyword: '',
    loading: false,
    message: '',
    selectedCD: null,
    stores: [],
    reportLoading: false,
    reportError: '',
    submittingStoreId: null,
    submitMessages: {},
    editingStoreId: null,
    editingReports: {},
  }
},

  methods: {
    async fetchCDs() {
  this.loading = true
  this.message = ''

  try {
    const response = await api.get('/cds')

    this.allCds = this.groupCDs(response.data)
    this.cds = this.allCds

    if (this.cds.length === 0) {
      this.message = 'No CDs found.'
    }
  } catch (error) {
    console.error('Error fetching CDs:', error)
    this.message = 'Failed to load CDs.'
  } finally {
    this.loading = false
  }
},

    searchCDs() {
      const keyword = this.searchKeyword.trim().toLowerCase()

      if (!keyword) {
        this.cds = this.allCds
      } else {
        this.cds = this.allCds.filter(cd =>
          cd.title.toLowerCase().includes(keyword) ||
          cd.artist.toLowerCase().includes(keyword)
        )
      }

      if (this.cds.length === 0) {
        this.message = 'No CDs found matching your search.'
      } else {
        this.message = ''
      }
    },

   async selectCD(cd) {
  this.selectedCD = cd
  this.stores = []
  this.reportError = ''
  this.reportLoading = true
  this.submitMessages = {}

  this.editingStoreId = null
  this.editingReports = {}

  try {
    // Get all stores
    const storeResponse = await api.get('/stores')
    this.stores = storeResponse.data

    // Initialize reports for each store and CD version
    this.stores.forEach(store => {
      store.reports = []

      cd.versions.forEach(version => {
        store.reports.push({
          cdId: version.id,
          version: version.version,
          stockStatus: 'UNKNOWN',
          reportedAt: null
        })
      })
    })

    // Get existing reports for each CD version
    for (const version of cd.versions) {
      const response = await api.get(
        `/cds/${version.id}/reports`
      )

      for (const report of response.data) {
        const store = this.stores.find(
          store => store.storeId === report.storeId
        )

        if (store) {
          const existingReport = store.reports.find(
            item => item.cdId === report.cdId
          )

          if (existingReport) {
            existingReport.stockStatus = report.stockStatus
            existingReport.reportedAt = report.reportedAt
          }
        }
      }
    }

  } catch (error) {
    console.error('Error fetching reports:', error)
    this.reportError = 'Failed to load stock reports.'
  } finally {
    this.reportLoading = false
  }
},

    groupCDs(cds) {
        const groupedCDs = []

        cds.forEach(cd => {
        const existingCD = groupedCDs.find(item =>
        item.title === cd.title &&
        item.artist === cd.artist
    )

    if (existingCD) {
      existingCD.versions.push(cd)
    } else {
      groupedCDs.push({
        title: cd.title,
        artist: cd.artist,
        releaseDate: cd.releaseDate,
        jacketImageUrl: cd.jacketImageUrl,
        versions: [cd]
      })
    }
  })

        return groupedCDs
    },

    async submitReports(store) {
  this.submittingStoreId = store.storeId
  this.submitMessages[store.storeId] = ''

  try {
    const reports = []

    for (const report of this.editingReports[store.storeId]) {
      reports.push({
        cdId: report.cdId,
        stockStatus: report.stockStatus
      })
    }

    await api.post(
      `/stores/${store.storeId}/reports`,
      { reports: reports }
    )

    // Close the report form
    this.editingStoreId = null
    delete this.editingReports[store.storeId]

    // Reload the latest reports
    await this.selectCD(this.selectedCD)

    this.submitMessages[store.storeId] =
      'Reports submitted successfully.'

  } catch (error) {
    console.error('Error submitting reports:', error)

    this.submitMessages[store.storeId] =
      'Failed to submit reports.'

    } finally {
    this.submittingStoreId = null
    }
    },

    startReport(store) {
  this.editingStoreId = store.storeId

  // Create a copy so the original reports
  // are not changed before submission.
  this.editingReports[store.storeId] =
    store.reports.map(report => ({ ...report }))

  this.submitMessages[store.storeId] = ''
},

cancelReport(store) {
  this.editingStoreId = null
  delete this.editingReports[store.storeId]
},

getStatusLabel(status) {
  if (status === 'IN_STOCK') {
    return 'In stock'
  }

  if (status === 'SOLD_OUT') {
    return 'Sold out'
  }

  return 'Unknown'
}
  },

  mounted() {
    this.fetchCDs()
  }
}
</script>


<template>
  <main class="cd-page">
    <h1>CD Collection</h1>

    <!-- Search -->
    <div class="search-container">
      <input
        v-model="searchKeyword"
        type="text"
        placeholder="Search by title or artist..."
        @keyup.enter="searchCDs"
      />

      <button @click="searchCDs">
        Search
      </button>
    </div>

    <!-- CD List -->
    <p v-if="loading">Loading CDs...</p>
    <p v-else-if="message">{{ message }}</p>

    <div v-else class="cd-list">
      <div
        v-for="cd in cds"
        :key="cd.title + cd.artist"
        class="cd-card"
        @click="selectCD(cd)"
      >
        <img
          :src="cd.jacketImageUrl"
          :alt="cd.title"
          class="cd-image"
        />

        <div class="cd-info">
          <h2>{{ cd.title }}</h2>
          <p class="artist">{{ cd.artist }}</p>
          <p>Release Date: {{ cd.releaseDate }}</p>
          <p>{{ cd.versions.length }} versions available</p>
        </div>
      </div>
    </div>

    <!-- Stock Reports -->
    <div v-if="selectedCD" class="report-section">
      <h2>Stock Reports: {{ selectedCD.title }}</h2>
      <p class="report-description">
        Check and update stock availability at each store.
      </p>

      <p v-if="reportLoading">Loading reports...</p>
      <p v-else-if="reportError" class="error-message">
        {{ reportError }}
      </p>

      
<div v-else class="report-list">
  <div
    v-for="store in stores"
    :key="store.storeId"
    class="report-card"
  >
    <div class="store-header">
      <h3>{{ store.name }}</h3>
      <span class="store-region">{{ store.region }}</span>
    </div>

    <p class="store-address">{{ store.address }}</p>

    <!-- View Mode -->
    <div
      v-for="report in store.reports"
      :key="report.cdId"
      class="version-row"
    >
      <h4>{{ report.version }}</h4>

      <p class="status-display">
        Stock Status: {{ getStatusLabel(report.stockStatus) }}
      </p>

      <p v-if="report.reportedAt" class="last-updated">
        Last Updated: {{ report.reportedAt }}
      </p>

      <p v-else class="no-report">
        No previous report.
      </p>
    </div>

    <!-- Button to open report form -->
    <button
      v-if="editingStoreId !== store.storeId"
      class="submit-button"
      @click="startReport(store)"
    >
      Submit Report
    </button>

    <!-- Report Form -->
    <div
      v-else
      class="report-editor"
    >
      <h4>Update Stock Status</h4>

      <div
        v-for="report in editingReports[store.storeId]"
        :key="report.cdId"
        class="edit-version-row"
      >
        <h4>{{ report.version }}</h4>

        <label>Stock Status</label>

        <select v-model="report.stockStatus">
          <option value="IN_STOCK">In stock</option>
          <option value="SOLD_OUT">Sold out</option>
          <option value="UNKNOWN">Unknown</option>
        </select>
      </div>

      <div class="form-buttons">
        <button
          class="submit-button"
          @click="submitReports(store)"
          :disabled="submittingStoreId === store.storeId"
        >
          {{ submittingStoreId === store.storeId
            ? 'Submitting...'
            : 'Submit' }}
        </button>

        <button
          class="cancel-button"
          @click="cancelReport(store)"
          :disabled="submittingStoreId === store.storeId"
        >
          Cancel
        </button>
      </div>
    </div>

    <p
      v-if="submitMessages[store.storeId]"
      class="submit-message"
    >
      {{ submitMessages[store.storeId] }}
    </p>
  </div>
</div>
</div>
  </main>
</template>




<style scoped>
.cd-page {
  max-width: 1100px;
  margin: 0 auto;
  padding: 40px 24px;
  color: var(--color-text);
}

.cd-page h1 {
  margin-bottom: 24px;
  font-size: 30px;
}

/* Search */
.search-container {
  display: flex;
  gap: 10px;
  margin-bottom: 32px;
}

.search-container input {
  flex: 1;
  padding: 12px 14px;
  border: 1px solid var(--color-secondary);
  border-radius: 10px;
  background: white;
  font-size: 15px;
}

.search-container button,
.submit-button {
  padding: 12px 22px;
  border: none;
  border-radius: 10px;
  background: var(--color-primary);
  color: white;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.2s, transform 0.2s;
}

.search-container button:hover,
.submit-button:hover {
  background: #e56880;
  transform: translateY(-1px);
}

/* CD List */
.cd-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 24px;
}

.cd-card {
  border: 1px solid #f5d5d9;
  border-radius: 16px;
  overflow: hidden;
  background: white;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.cd-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 6px 18px rgba(244, 124, 145, 0.18);
}

.cd-image {
  width: 100%;
  aspect-ratio: 1 / 1;
  object-fit: cover;
  display: block;
}

.cd-info {
  padding: 16px;
}

.cd-info h2 {
  margin: 0 0 8px;
  font-size: 20px;
  color: var(--color-text);
}

.cd-info p {
  margin: 6px 0;
  font-size: 14px;
  color: #806d76;
}

.artist {
  font-weight: bold;
}

/* Report Section */
.report-section {
  margin-top: 48px;
}

.report-section > h2 {
  margin-bottom: 8px;
  font-size: 24px;
}

.report-description {
  margin-bottom: 24px;
  color: #806d76;
}

.report-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 20px;
}

/* Store Cards */
.report-card {
  padding: 22px;
  border: 1px solid #f5d5d9;
  border-radius: 16px;
  background: white;
  box-shadow: 0 3px 10px rgba(244, 124, 145, 0.08);
}

.store-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
}

.store-header h3 {
  margin: 0;
  font-size: 20px;
}

.store-region {
  padding: 5px 10px;
  border-radius: 20px;
  background: var(--color-accent);
  color: var(--color-text);
  font-size: 12px;
}

.store-address {
  margin: 8px 0 20px;
  color: #806d76;
  font-size: 14px;
}

/* Version and Stock Status */
.version-row {
  padding: 16px 0;
  border-top: 1px solid #f5d5d9;
}

.version-row h4 {
  margin: 0 0 12px;
  font-size: 16px;
}

.status-display {
  display: inline-block;
  margin: 10px 0;
  padding: 6px 12px;
  border-radius: 20px;
  background: var(--color-accent);
  color: var(--color-text);
  font-size: 14px;
  font-weight: 600;
}

.last-updated,
.no-report {
  margin: 8px 0 0;
  font-size: 12px;
  color: #947f88;
}

/* Report Editor */
.report-editor {
  margin-top: 18px;
  padding: 18px;
  border: 1px solid var(--color-secondary);
  border-radius: 12px;
  background: #fff8fa;
}

.report-editor > h4 {
  margin: 0 0 16px;
}

.edit-version-row {
  margin-bottom: 18px;
}

.edit-version-row h4 {
  margin-bottom: 8px;
}

.edit-version-row label {
  display: block;
  margin-bottom: 6px;
  font-size: 14px;
}

.edit-version-row select {
  width: 100%;
  padding: 10px;
  border: 1px solid var(--color-secondary);
  border-radius: 8px;
  background: white;
  color: var(--color-text);
}

/* Form Buttons */
.form-buttons {
  display: flex;
  gap: 10px;
}

.form-buttons button {
  flex: 1;
  margin-top: 0;
}

.cancel-button {
  padding: 11px;
  border: 1px solid var(--color-secondary);
  border-radius: 10px;
  background: white;
  color: var(--color-text);
  cursor: pointer;
}

.cancel-button:hover {
  background: var(--color-accent);
}

.submit-button:disabled,
.cancel-button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
}

.submit-message {
  margin: 12px 0 0;
  color: #26834a;
  font-size: 14px;
}

.error-message {
  color: #c0392b;
}

/* Mobile */
@media (max-width: 600px) {
  .cd-page {
    padding: 24px 16px;
  }

  .report-list {
    grid-template-columns: 1fr;
  }

  .search-container {
    flex-direction: column;
  }
}
</style>



