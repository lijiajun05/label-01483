<template>
  <div class="app-card" @click="handleClick">
    <div class="app-card__header">
      <div class="app-card__icon">
        <LazyImage 
          :src="appIcon" 
          :alt="app.name" 
          :fallback="defaultIcon"
        />
      </div>
      <div class="app-card__info">
        <h3 class="app-card__name">{{ app.name }}</h3>
        <span class="app-card__category">{{ app.category }}</span>
      </div>
    </div>
    
    <p class="app-card__desc">{{ app.description }}</p>
    
    <div class="app-card__meta">
      <div class="app-card__meta-item">
        <IconVersion :size="14" />
        <span>{{ app.latestVersion || '1.0.0' }}</span>
      </div>
      <div class="app-card__meta-item">
        <IconCalendar :size="14" />
        <span>{{ formatDate(app.updateTime) }}</span>
      </div>
      <div class="app-card__meta-item">
        <IconDownload :size="14" />
        <span>{{ formatDownloads(app.downloads) }}</span>
      </div>
    </div>
    
    <div class="app-card__links" v-if="app.quickLinks && app.quickLinks.length > 0">
      <a 
        v-for="link in app.quickLinks.slice(0, 3)" 
        :key="link.id"
        :href="link.url"
        :title="link.title"
        class="app-card__link"
        target="_blank"
        rel="noopener noreferrer"
        @click.stop
      >
        <component :is="getLinkIcon(link.linkType)" :size="16" />
      </a>
    </div>
    
    <div class="app-card__action">
      <button class="btn btn--primary btn--sm" @click.stop="handleDownload">
        <IconDownload :size="16" />
        <span>下载</span>
      </button>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { IconVersion, IconCalendar, IconDownload, IconWebsite, IconDocs, IconCommunity, IconFeedback } from './icons'
import LazyImage from './LazyImage.vue'

const props = defineProps({
  app: {
    type: Object,
    required: true
  }
})

const router = useRouter()

const defaultIcon = '/images/default-icon.svg'

// 使用后端返回的icon字段，如果是相对路径则直接使用（nginx会代理/images/）
const appIcon = computed(() => {
  if (!props.app.icon) return defaultIcon
  // 如果是完整URL直接使用
  if (props.app.icon.startsWith('http')) return props.app.icon
  // 相对路径直接使用，nginx会代理/images/到后端
  return props.app.icon
})

const getLinkIcon = (type) => {
  const iconMap = {
    website: IconWebsite,
    docs: IconDocs,
    community: IconCommunity,
    feedback: IconFeedback
  }
  return iconMap[type] || IconWebsite
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

const formatDownloads = (count) => {
  if (!count) return '0'
  if (count >= 10000000) {
    return (count / 10000000).toFixed(1) + '千万'
  }
  if (count >= 10000) {
    return (count / 10000).toFixed(1) + '万'
  }
  return count.toString()
}

const handleClick = () => {
  router.push(`/app/${props.app.id}`)
}

const handleDownload = () => {
  ElMessage.success('正在跳转到下载页面...')
  router.push(`/app/${props.app.id}`)
}
</script>

<style lang="scss" scoped>
.app-card {
  background: #ffffff;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -2px rgba(0, 0, 0, 0.1);
  border: 1px solid #f1f5f9;
  cursor: pointer;
  transition: all 0.25s ease;
  display: flex;
  flex-direction: column;
  gap: 16px;

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 8px 10px -6px rgba(0, 0, 0, 0.1);
    border-color: #e2e8f0;
  }

  &__header {
    display: flex;
    align-items: center;
    gap: 16px;
  }

  &__icon {
    width: 64px;
    height: 64px;
    border-radius: 14px;
    overflow: hidden;
    flex-shrink: 0;
    background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
  }

  &__info {
    flex: 1;
    min-width: 0;
  }

  &__name {
    font-size: 17px;
    font-weight: 600;
    color: #1e293b;
    margin: 0 0 4px 0;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  &__category {
    font-size: 13px;
    color: #6366f1;
    background: rgba(99, 102, 241, 0.1);
    padding: 2px 10px;
    border-radius: 20px;
    display: inline-block;
  }

  &__desc {
    font-size: 14px;
    color: #64748b;
    line-height: 1.6;
    margin: 0;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }

  &__meta {
    display: flex;
    flex-wrap: wrap;
    gap: 16px;
  }

  &__meta-item {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 13px;
    color: #94a3b8;

    svg {
      flex-shrink: 0;
    }
  }

  &__links {
    display: flex;
    gap: 8px;
    padding-top: 8px;
    border-top: 1px solid #f1f5f9;
  }

  &__link {
    width: 36px;
    height: 36px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 10px;
    background: #f8fafc;
    color: #64748b;
    transition: all 0.2s ease;

    &:hover {
      background: #6366f1;
      color: white;
      transform: translateY(-2px);
    }
  }

  &__action {
    margin-top: auto;
    padding-top: 8px;

    .btn {
      width: 100%;
      padding: 10px 16px;
      font-size: 14px;
      border-radius: 10px;
    }
  }
}

@media (max-width: 640px) {
  .app-card {
    padding: 16px;

    &__icon {
      width: 56px;
      height: 56px;
      border-radius: 12px;
    }

    &__name {
      font-size: 16px;
    }

    &__meta {
      gap: 12px;
    }
  }
}
</style>
