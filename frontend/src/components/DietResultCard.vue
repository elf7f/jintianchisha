<script setup>
import { computed } from 'vue'

const props = defineProps({
  result: {
    type: Object,
    default: null,
  },
  rawContent: {
    type: String,
    default: '',
  },
  compact: {
    type: Boolean,
    default: false,
  },
})

const alternatives = computed(() => props.result?.alternatives || [])
const hasStructuredResult = computed(() => Boolean(props.result?.recommendation))
</script>

<template>
  <div v-if="hasStructuredResult" class="result-card" :class="{ compact }">
    <section class="result-hero">
      <span class="result-label">推荐方案</span>
      <h4>{{ result.recommendation }}</h4>
    </section>

    <div v-if="!compact" class="result-grid">
      <article class="result-block">
        <span class="result-label">推荐理由</span>
        <p>{{ result.reason }}</p>
      </article>
      <article class="result-block">
        <span class="result-label">预算参考</span>
        <p>{{ result.budgetReference }}</p>
      </article>
      <article class="result-block">
        <span class="result-label">营养建议</span>
        <p>{{ result.nutritionAdvice }}</p>
      </article>
      <article class="result-block">
        <span class="result-label">执行建议</span>
        <p>{{ result.executionTips }}</p>
      </article>
    </div>

    <section class="alternative-panel">
      <span class="result-label">替换方案</span>
      <div class="alternative-list">
        <span
          v-for="(item, index) in alternatives"
          :key="`${item}-${index}`"
          class="alternative-chip"
        >
          {{ item }}
        </span>
      </div>
    </section>
  </div>

  <pre v-else-if="rawContent" class="mono-block fallback-block">{{ rawContent }}</pre>
</template>

<style scoped>
.result-card {
  display: grid;
  gap: 16px;
}

.result-hero,
.result-block,
.alternative-panel {
  padding: 18px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.72);
  border: 1px solid var(--line);
}

.result-hero h4 {
  margin: 8px 0 0;
  font-size: 24px;
  line-height: 1.4;
}

.result-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.result-block p,
.alternative-panel {
  margin: 0;
  color: var(--text);
  line-height: 1.7;
}

.result-label {
  display: inline-flex;
  color: var(--primary-deep);
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.alternative-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 10px;
}

.alternative-chip {
  display: inline-flex;
  align-items: center;
  padding: 10px 14px;
  border-radius: 999px;
  background: rgba(181, 92, 55, 0.1);
  color: var(--primary-deep);
  line-height: 1.4;
}

.compact .result-grid {
  display: none;
}

.compact .result-hero,
.compact .alternative-panel {
  padding: 14px;
  border-radius: 16px;
}

.compact .result-hero h4 {
  font-size: 16px;
}

.compact .alternative-chip {
  padding: 8px 12px;
  font-size: 12px;
}

.fallback-block {
  padding: 18px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.72);
  border: 1px solid var(--line);
}

@media (max-width: 768px) {
  .result-grid {
    grid-template-columns: 1fr;
  }
}
</style>
