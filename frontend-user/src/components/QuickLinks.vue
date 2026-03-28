<template>
  <div class="quick-links" v-if="links && links.length > 0">
    <h4 class="quick-links__title">快速访问</h4>
    <div class="quick-links__list">
      <a
        v-for="link in links"
        :key="link.id"
        :href="link.url"
        class="quick-links__item"
        target="_blank"
        rel="noopener noreferrer"
      >
        <div class="quick-links__icon" :class="`quick-links__icon--${link.linkType}`">
          <component :is="getLinkIcon(link.linkType)" :size="20" />
        </div>
        <div class="quick-links__info">
          <span class="quick-links__name">{{ link.title }}</span>
          <span class="quick-links__type">{{ getLinkTypeName(link.linkType) }}</span>
        </div>
        <IconArrowRight class="quick-links__arrow" :size="16" />
      </a>
    </div>
  </div>
</template>

<script setup>
import { IconWebsite, IconDocs, IconCommunity, IconFeedback, IconArrowRight } from './icons'

defineProps({
  links: {
    type: Array,
    default: () => []
  }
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

const getLinkTypeName = (type) => {
  const nameMap = {
    website: '官方网站',
    docs: '帮助文档',
    community: '开发者社区',
    feedback: '问题反馈'
  }
  return nameMap[type] || '链接'
}
</script>

<style lang="scss" scoped>
.quick-links {
  &__title {
    font-size: 16px;
    font-weight: 600;
    color: #1e293b;
    margin: 0 0 16px 0;
  }

  &__list {
    display: flex;
    flex-direction: column;
    gap: 10px;
  }

  &__item {
    display: flex;
    align-items: center;
    gap: 14px;
    padding: 14px 16px;
    background: #f8fafc;
    border: 1px solid #e2e8f0;
    border-radius: 12px;
    text-decoration: none;
    transition: all 0.2s ease;

    &:hover {
      background: #ffffff;
      border-color: #6366f1;
      box-shadow: 0 4px 12px rgba(99, 102, 241, 0.15);
      transform: translateX(4px);

      .quick-links__arrow {
        opacity: 1;
        transform: translateX(0);
      }
    }
  }

  &__icon {
    width: 44px;
    height: 44px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 12px;
    flex-shrink: 0;

    &--website {
      background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
      color: white;
    }

    &--docs {
      background: linear-gradient(135deg, #10b981 0%, #059669 100%);
      color: white;
    }

    &--community {
      background: linear-gradient(135deg, #8b5cf6 0%, #6d28d9 100%);
      color: white;
    }

    &--feedback {
      background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
      color: white;
    }
  }

  &__info {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 2px;
    min-width: 0;
  }

  &__name {
    font-size: 14px;
    font-weight: 500;
    color: #1e293b;
  }

  &__type {
    font-size: 12px;
    color: #94a3b8;
  }

  &__arrow {
    color: #94a3b8;
    opacity: 0;
    transform: translateX(-8px);
    transition: all 0.2s ease;
  }
}

@media (max-width: 640px) {
  .quick-links {
    &__item {
      padding: 12px 14px;
    }

    &__icon {
      width: 40px;
      height: 40px;
    }

    &__arrow {
      display: none;
    }
  }
}
</style>
