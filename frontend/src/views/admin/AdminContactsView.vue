<!--
  AdminContactsView — View and manage contact form submissions.
  Card-based layout: works well on mobile (where the dealership admin lives) and desktop.
-->
<template>
  <div>
    <div class="flex items-center justify-between mb-6">
      <div>
        <h1 class="text-2xl font-bold text-gray-900">Contact Submissions</h1>
        <p class="text-gray-500 text-sm mt-1">{{ contacts.length }} submission{{ contacts.length !== 1 ? 's' : '' }}</p>
      </div>
    </div>

    <!-- Loading -->
    <div v-if="loading" class="space-y-3">
      <div v-for="n in 5" :key="n" class="h-24 bg-gray-200 rounded-xl animate-pulse"></div>
    </div>

    <!-- Empty -->
    <div v-else-if="!contacts.length" class="text-center py-20 text-gray-400">
      <p class="text-lg font-medium">No submissions yet.</p>
    </div>

    <!-- Cards -->
    <div v-else class="space-y-3">
      <div
        v-for="c in contacts"
        :key="c.id"
        class="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden"
      >
        <!-- Header row (tap to expand) -->
        <button
          type="button"
          class="w-full text-left px-4 py-3 sm:px-5 sm:py-4 flex items-start gap-3 hover:bg-gray-50 transition-colors"
          @click="expanded === c.id ? expanded = null : expanded = c.id"
        >
          <div class="flex-1 min-w-0">
            <!-- Vehicle line — the thing dad needs to see first -->
            <div class="flex items-center gap-2 mb-1">
              <span
                v-if="c.carId && carMap[c.carId]"
                class="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full bg-primary-50 text-primary-700 text-xs font-semibold"
              >
                <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                    d="M8 17l4 4 4-4m-4-5v9M20.88 18.09A5 5 0 0018 9h-1.26A8 8 0 103 16.29"/>
                </svg>
                {{ carMap[c.carId].year }} {{ carMap[c.carId].make }} {{ carMap[c.carId].model }}
                <span v-if="carMap[c.carId].trim">{{ carMap[c.carId].trim }}</span>
              </span>
              <span
                v-else-if="c.carId"
                class="inline-flex items-center px-2.5 py-1 rounded-full bg-gray-100 text-gray-500 text-xs font-medium"
                title="This car may have been removed from inventory"
              >
                Car #{{ c.carId }}
              </span>
              <span
                v-else
                class="inline-flex items-center px-2.5 py-1 rounded-full bg-gray-100 text-gray-600 text-xs font-medium"
              >
                General inquiry
              </span>
            </div>

            <!-- Name + date -->
            <div class="flex items-baseline justify-between gap-2">
              <p class="font-semibold text-gray-900 truncate">{{ c.name }}</p>
              <p class="text-xs text-gray-400 flex-shrink-0">{{ formatDate(c.createdAt) }}</p>
            </div>

            <!-- Message preview -->
            <p v-if="c.message" class="text-sm text-gray-500 mt-1 line-clamp-1">{{ c.message }}</p>
          </div>

          <svg
            class="w-5 h-5 text-gray-400 flex-shrink-0 mt-1 transition-transform"
            :class="expanded === c.id ? 'rotate-180' : ''"
            fill="none" stroke="currentColor" viewBox="0 0 24 24"
          >
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7"/>
          </svg>
        </button>

        <!-- Expanded details -->
        <div v-if="expanded === c.id" class="border-t border-gray-100 bg-gray-50 px-4 py-4 sm:px-5 space-y-3">
          <!-- Contact — tappable on phone -->
          <div class="flex flex-col sm:flex-row sm:gap-6 gap-2">
            <a
              :href="'tel:' + c.phone"
              v-if="c.phone"
              class="inline-flex items-center gap-2 text-primary-600 font-semibold text-sm"
              @click.stop
            >
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                  d="M3 5a2 2 0 012-2h3.28a1 1 0 01.948.684l1.498 4.493a1 1 0 01-.502 1.21l-2.257 1.13a11.042 11.042 0 005.516 5.516l1.13-2.257a1 1 0 011.21-.502l4.493 1.498a1 1 0 01.684.949V19a2 2 0 01-2 2h-1C9.716 21 3 14.284 3 6V5z"/>
              </svg>
              {{ c.phone }}
            </a>
            <a
              :href="'mailto:' + c.email"
              class="inline-flex items-center gap-2 text-primary-600 font-semibold text-sm break-all"
              @click.stop
            >
              <svg class="w-4 h-4 flex-shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                  d="M3 8l7.89 5.26a2 2 0 002.22 0L21 8M5 19h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z"/>
              </svg>
              {{ c.email }}
            </a>
          </div>

          <!-- Full message -->
          <div>
            <p class="text-xs uppercase tracking-wide text-gray-400 font-semibold mb-1">Message</p>
            <p class="text-sm text-gray-700 whitespace-pre-wrap">{{ c.message }}</p>
          </div>

          <!-- Link to car -->
          <div v-if="c.carId && carMap[c.carId]">
            <router-link
              :to="`/inventory/${c.carId}`"
              class="inline-flex items-center gap-1.5 text-primary-600 hover:text-primary-700 font-medium text-sm"
              @click.stop
            >
              View vehicle listing
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 8l4 4m0 0l-4 4m4-4H3"/>
              </svg>
            </router-link>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getContactSubmissions, getInventory } from '../../api'

const contacts = ref([])
const carMap   = ref({})
const loading  = ref(true)
const expanded = ref(null)

onMounted(async () => {
  try {
    // Fetch contacts + inventory (all statuses so sold/pending cars still resolve).
    const [contactsRes, availableRes, soldRes, pendingRes] = await Promise.all([
      getContactSubmissions(),
      getInventory({ size: 500, status: 'available' }),
      getInventory({ size: 500, status: 'sold' }),
      getInventory({ size: 500, status: 'pending' }),
    ])
    contacts.value = contactsRes.data
    for (const res of [availableRes, soldRes, pendingRes]) {
      const cars = res.data?.content ?? res.data ?? []
      cars.forEach(c => { carMap.value[c.id] = c })
    }
  } finally {
    loading.value = false
  }
})

function formatDate(dt) {
  if (!dt) return '—'
  return new Date(dt).toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' })
}
</script>
