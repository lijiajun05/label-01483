<template>
  <div class="lazy-image" :class="{ 'lazy-image--loaded': isLoaded, 'lazy-image--error': hasError }">
    <div v-if="!isLoaded && !hasError" class="lazy-image__placeholder">
      <div class="lazy-image__skeleton"></div>
    </div>
    <img
      ref="imageRef"
      :src="currentSrc"
      :alt="alt"
      :class="imgClass"
      @load="handleLoad"
      @error="handleError"
    />
    <div v-if="hasError" class="lazy-image__error">
      <IconError :size="24" />
      <span>加载失败</span>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch, computed } from 'vue'
import { IconError } from './icons'

const props = defineProps({
  src: {
    type: String,
    required: true
  },
  alt: {
    type: String,
    default: ''
  },
  placeholder: {
    type: String,
    default: ''
  },
  fallback: {
    type: String,
    default: '/images/default-icon.svg'
  },
  imgClass: {
    type: String,
    default: ''
  },
  rootMargin: {
    type: String,
    default: '50px'
  },
  threshold: {
    type: Number,
    default: 0.1
  }
})

const emit = defineEmits(['load', 'error'])

const imageRef = ref(null)
const isLoaded = ref(false)
const hasError = ref(false)
const isIntersecting = ref(false)

const currentSrc = computed(() => {
  if (!isIntersecting.value) {
    return props.placeholder || 'data:image/gif;base64,R0lGODlhAQABAIAAAAAAAP///yH5BAEAAAAALAAAAAABAAEAAAIBRAA7'
  }
  return props.src
})

let observer = null

const handleLoad = () => {
  if (isIntersecting.value) {
    isLoaded.value = true
    hasError.value = false
    emit('load')
  }
}

const handleError = (e) => {
  if (isIntersecting.value && props.src) {
    if (props.fallback && e.target.src !== props.fallback) {
      e.target.src = props.fallback
    } else {
      hasError.value = true
      emit('error')
    }
  }
}

const setupObserver = () => {
  if (!('IntersectionObserver' in window)) {
    isIntersecting.value = true
    return
  }

  observer = new IntersectionObserver(
    (entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          isIntersecting.value = true
          observer?.disconnect()
        }
      })
    },
    {
      rootMargin: props.rootMargin,
      threshold: props.threshold
    }
  )

  if (imageRef.value) {
    observer.observe(imageRef.value)
  }
}

onMounted(() => {
  setupObserver()
})

onUnmounted(() => {
  observer?.disconnect()
})

watch(() => props.src, () => {
  isLoaded.value = false
  hasError.value = false
})
</script>

<style lang="scss" scoped>
.lazy-image {
  position: relative;
  overflow: hidden;
  width: 100%;
  height: 100%;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    opacity: 0;
    transition: opacity 0.3s ease;
  }

  &--loaded img {
    opacity: 1;
  }

  &__placeholder {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #f1f5f9;
  }

  &__skeleton {
    width: 100%;
    height: 100%;
    background: linear-gradient(90deg, #e2e8f0 25%, #f1f5f9 50%, #e2e8f0 75%);
    background-size: 200% 100%;
    animation: skeleton-loading 1.5s infinite;
  }

  &__error {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 8px;
    background: #f8fafc;
    color: #94a3b8;
    font-size: 12px;
  }
}

@keyframes skeleton-loading {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}
</style>
