<template>
  <PageLayout>

    <!-- Page header -->
    <div class="bg-dark-800 pt-28 pb-14">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <h1 class="text-4xl font-extrabold text-white" data-aos="fade-up">
          Financing
        </h1>
        <p class="text-gray-300 mt-4 max-w-2xl text-lg leading-relaxed" data-aos="fade-up" data-aos-delay="100">
          Apply through our lending partner, Credit Acceptance — all credit situations welcome.
        </p>
      </div>
    </div>

    <!-- Apply with Credit Acceptance -->
    <section class="py-16 bg-primary-50">
      <div class="max-w-5xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="bg-white rounded-2xl shadow-sm border border-primary-100 p-8 md:p-12">
          <div class="grid md:grid-cols-5 gap-10 items-center">

            <!-- QR code -->
            <div class="md:col-span-2 flex justify-center" data-aos="fade-up">
              <div class="bg-white p-4 rounded-xl border-2 border-gray-200">
                <img
                  src="/credit-acceptance-qr.png"
                  alt="Scan to apply for financing with Credit Acceptance"
                  class="w-48 h-48 md:w-56 md:h-56"
                  width="224"
                  height="224"
                />
              </div>
            </div>

            <!-- Copy + CTA -->
            <div class="md:col-span-3 text-center md:text-left" data-aos="fade-up" data-aos-delay="100">
              <p class="text-xs font-semibold tracking-wider uppercase text-primary-600 mb-2">
                Lending Partner
              </p>
              <h2 class="text-2xl md:text-3xl font-extrabold text-gray-900 mb-3">
                Apply with Credit Acceptance
              </h2>
              <p class="text-gray-600 leading-relaxed mb-6">
                Credit Acceptance works with buyers of all credit situations. Scan the QR code with your phone's camera, or tap the button below to start your application.
              </p>
              <a
                href="https://monaca.startyourcreditapproval.com?utm_medium=button&utm_source=dealer&utm_campaign=credit_app"
                target="_blank"
                rel="noopener noreferrer"
                class="btn-primary text-base px-8 py-3 inline-block"
              >
                Apply Online
              </a>
            </div>

          </div>
        </div>
      </div>
    </section>

  </PageLayout>
</template>

<script setup>
import PageLayout from '../components/layout/PageLayout.vue'
import { usePageMeta } from '../composables/usePageMeta'

usePageMeta({
  title:       'Financing',
  description: 'Apply for auto financing at Monaca Auto Sales through our lending partner Credit Acceptance. All credit situations welcome.',
  path:        '/financing',
})
</script>
