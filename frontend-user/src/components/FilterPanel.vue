<template>
  <div class="filter-panel">
    <div class="filter-panel__section">
      <span class="filter-panel__label">
        <IconFilter :size="16" />
        分类
      </span>
      <div class="filter-panel__tags">
        <button
          class="filter-panel__tag"
          :class="{ 'filter-panel__tag--active': !selectedCategory }"
          @click="handleCategoryChange('')"
        >
          全部
        </button>
        <button
          v-for="cat in categories"
          :key="cat"
          class="filter-panel__tag"
          :class="{ 'filter-panel__tag--active': selectedCategory === cat }"
          @click="handleCategoryChange(cat)"
        >
          {{ cat }}
        </button>
      </div>
    </div>

    <div class="filter-panel__section">
      <span class="filter-panel__label">
        <IconSort :size="16" />
        排序
      </span>
      <div class="filter-panel__options">
        <button
          v-for="option in sortOptions"
          :key="option.value"
          class="filter-panel__option"
          :class="{ 'filter-panel__option--active': selectedSort === option.value }"
          @click="handleSortChange(option.value)"
        >
          {{ option.label }}
          <span v-if="selectedSort === option.value" class="filter-panel__order" @click.stop="toggleOrder">
            {{ sortOrder === 'desc' ? '↓' : '↑' }}
          </span>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { IconFilter, IconSort } from './icons'

const props = defineProps({
  categories: {
    type: Array,
    default: () => []
  },
  category: {
    type: String,
    default: ''
  },
  sortBy: {
    type: String,
    default: 'updateTime'
  },
  sortOrder: {
    type: String,
    default: 'desc'
  }
})

const emit = defineEmits(['update:category', 'update:sortBy', 'update:sortOrder', 'change'])

const selectedCategory = ref(props.category)
const selectedSort = ref(props.sortBy)
const sortOrder = ref(props.sortOrder)

const sortOptions = [
  { label: '更新时间', value: 'updateTime' },
  { label: '下载量', value: 'downloads' }
]

watch(() => props.category, (val) => {
  selectedCategory.value = val
})

watch(() => props.sortBy, (val) => {
  selectedSort.value = val
})

watch(() => props.sortOrder, (val) => {
  sortOrder.value = val
})

const handleCategoryChange = (cat) => {
  selectedCategory.value = cat
  emit('update:category', cat)
  emitChange()
}

const handleSortChange = (sort) => {
  if (selectedSort.value === sort) {
    toggleOrder()
  } else {
    selectedSort.value = sort
    sortOrder.value = 'desc'
    emit('update:sortBy', sort)
    emit('update:sortOrder', 'desc')
    emitChange()
  }
}

const toggleOrder = () => {
  sortOrder.value = sortOrder.value === 'desc' ? 'asc' : 'desc'
  emit('update:sortOrder', sortOrder.value)
  emitChange()
}

const emitChange = () => {
  emit('change', {
    category: selectedCategory.value,
    sortBy: selectedSort.value,
    sortOrder: sortOrder.value
  })
}
</script>

<style lang="scss" scoped>
.filter-panel {
  display: flex;
  flex-direction: column;
  gap: 20px;
  padding: 20px;
  background: #ffffff;
  border-radius: 16px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
  border: 1px solid #f1f5f9;

  &__section {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }

  &__label {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 14px;
    font-weight: 600;
    color: #1e293b;
    padding-bottom: 8px;
    border-bottom: 1px solid #f1f5f9;
  }

  &__tags {
    display: flex;
    flex-direction: column;
    gap: 6px;
  }

  &__tag {
    display: flex;
    align-items: center;
    width: 100%;
    padding: 10px 14px;
    font-size: 14px;
    color: #64748b;
    background: #f8fafc;
    border: 1px solid transparent;
    border-radius: 10px;
    cursor: pointer;
    transition: all 0.2s ease;
    text-align: left;

    &:hover {
      background: #f1f5f9;
      color: #475569;
    }

    &--active {
      color: #6366f1;
      background: rgba(99, 102, 241, 0.1);
      border-color: rgba(99, 102, 241, 0.3);
      font-weight: 500;

      &:hover {
        background: rgba(99, 102, 241, 0.15);
      }
    }
  }

  &__options {
    display: flex;
    flex-direction: column;
    gap: 6px;
  }

  &__option {
    display: flex;
    align-items: center;
    justify-content: space-between;
    width: 100%;
    padding: 10px 14px;
    font-size: 14px;
    color: #64748b;
    background: #f8fafc;
    border: 1px solid transparent;
    border-radius: 10px;
    cursor: pointer;
    transition: all 0.2s ease;
    text-align: left;
        min-width:100px;

    &:hover {
      background: #f1f5f9;
      color: #475569;
    }

    &--active {
      color: #6366f1;
      background: rgba(99, 102, 241, 0.1);
      border-color: rgba(99, 102, 241, 0.3);
      font-weight: 500;
    }
  }

  &__order {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 22px;
    height: 22px;
    font-size: 12px;
    background: #6366f1;
    color: white;
    border-radius: 6px;
    cursor: pointer;
    transition: all 0.2s ease;
    margin-left: 5px;


    &:hover {
      background: #4f46e5;
      transform: scale(1.1);
    }
  }
}

@media (max-width: 1024px) {
  .filter-panel {
    flex-direction: row;
    flex-wrap: wrap;
    gap: 16px;

    &__section {
      flex: 1;
      min-width: 200px;
    }

    &__tags,
    &__options {
      flex-direction: row;
      flex-wrap: wrap;
    }

    &__tag,
    &__option {
      width: auto;
      padding: 8px 16px;
    }
  }
}

@media (max-width: 768px) {
  .filter-panel {
    padding: 16px;
    gap: 12px;

    &__section {
      gap: 10px;
      min-width: 100%;
    }

    &__label {
      font-size: 13px;
      padding-bottom: 6px;
    }

    &__tag,
    &__option {
      padding: 8px 14px;
      font-size: 13px;
    }
  }
}
</style>
