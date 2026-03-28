<template>
  <div class="search-bar">
    <div class="search-bar__input-wrapper">
      <IconSearch class="search-bar__icon" :size="20" />
      <input
        v-model="searchValue"
        type="text"
        class="search-bar__input"
        placeholder="搜索应用名称或描述..."
        @keyup.enter="handleSearch"
        @input="handleInput"
      />
      <button 
        v-if="searchValue" 
        class="search-bar__clear"
        @click="handleClear"
      >
        <IconClose :size="16" />
      </button>
    </div>
    <button 
      class="search-bar__btn"
      :class="{ 'search-bar__btn--loading': loading }"
      :disabled="loading"
      @click="handleSearch"
    >
      <IconLoading v-if="loading" :size="18" />
      <span v-else>搜索</span>
    </button>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { IconSearch, IconClose, IconLoading } from './icons'

const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  },
  loading: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue', 'search'])

const searchValue = ref(props.modelValue)

watch(() => props.modelValue, (val) => {
  searchValue.value = val
})

const handleInput = () => {
  emit('update:modelValue', searchValue.value)
}

const handleSearch = () => {
  emit('search', searchValue.value)
}

const handleClear = () => {
  searchValue.value = ''
  emit('update:modelValue', '')
  emit('search', '')
}
</script>

<style lang="scss" scoped>
.search-bar {
  display: flex;
  gap: 12px;
  width: 100%;
  max-width: 600px;

  &__input-wrapper {
    flex: 1;
    position: relative;
    display: flex;
    align-items: center;
  }

  &__icon {
    position: absolute;
    left: 14px;
    color: #94a3b8;
    pointer-events: none;
  }

  &__input {
    width: 100%;
    height: 40px;
    padding: 0 40px 0 42px;
    font-size: 14px;
    color: #1e293b;
    background: #ffffff;
    border: 2px solid #e2e8f0;
    border-radius: 12px;
    outline: none;
    transition: all 0.2s ease;

    &::placeholder {
      color: #94a3b8;
    }

    &:hover {
      border-color: #cbd5e1;
    }

    &:focus {
      border-color: #6366f1;
      box-shadow: 0 0 0 4px rgba(99, 102, 241, 0.1);
    }
  }

  &__clear {
    position: absolute;
    right: 12px;
    width: 28px;
    height: 28px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #f1f5f9;
    border: none;
    border-radius: 8px;
    color: #64748b;
    cursor: pointer;
    transition: all 0.2s ease;

    &:hover {
      background: #e2e8f0;
      color: #1e293b;
    }
  }

  &__btn {
    height: 40px;
    padding: 0 20px;
    font-size: 14px;
    font-weight: 500;
    color: white;
    background: linear-gradient(135deg, #6366f1 0%, #4f46e5 100%);
    border: none;
    border-radius: 12px;
    cursor: pointer;
    transition: all 0.2s ease;
    white-space: nowrap;

    &:hover:not(:disabled) {
      background: linear-gradient(135deg, #818cf8 0%, #6366f1 100%);
      transform: translateY(-1px);
      box-shadow: 0 4px 12px rgba(99, 102, 241, 0.4);
    }

    &:active:not(:disabled) {
      transform: translateY(0);
    }

    &:disabled {
      opacity: 0.7;
      cursor: not-allowed;
    }

    &--loading {
      padding: 0 20px;
    }
  }
}

@media (max-width: 768px) {
  .search-bar {
    gap: 8px;
    max-width: none;

    &__input-wrapper {
      min-width: 0;
    }

    &__input {
      height: 40px;
      padding: 0 36px 0 40px;
      font-size: 14px;
      border-radius: 10px;
    }

    &__icon {
      left: 12px;
    }

    &__clear {
      right: 8px;
      width: 24px;
      height: 24px;
    }

    &__btn {
      height: 40px;
      padding: 0 16px;
      font-size: 14px;
      border-radius: 10px;
      flex-shrink: 0;
    }
  }
}
</style>
