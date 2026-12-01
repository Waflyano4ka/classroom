<script setup lang="ts">
import { computed } from "vue";
import { useDisplay } from "vuetify";
import ClassroomMemberAvatar from "@/components/avatrs/ClassroomMemberAvatar.vue";

import type { ClassroomMember } from '@/types/ClassroomMembers.ts'

const props = defineProps<{
  member: ClassroomMember
}>()

const { smAndDown } = useDisplay()

const displayName = computed(() => {
  const lastName = props.member.lastName?.trim() ?? ''
  const firstName = props.member.firstName?.trim() ?? ''
  const middleName = props.member.middleName?.trim() ?? ''

  if (smAndDown.value) {
    const initials = [
      firstName,
      middleName,
    ]
      .filter(Boolean)
      .map(name => `${name[0]}.`)
      .join('')

    return [lastName, initials].filter(Boolean).join(' ')
  }

  return [lastName, firstName, middleName]
    .filter(Boolean)
    .join(' ')
})
</script>

<template>
  <v-card
    class="member-card"
    color="accentbackground"
    elevation="0"
    rounded="pill"
  >
    <v-card-text class="d-flex align-center ga-3 pa-2">
      <ClassroomMemberAvatar
        class="card-avatar flex-shrink-0"
        :last-name="member.lastName"
        :first-name="member.firstName"
        :login="member.username ?? 'unknown'"
      />

      <div class="member-info">
        <div class="member-name">
          {{ displayName || '' }}
        </div>

        <div class="member-username">
          @{{ member.username }}
        </div>
      </div>

      <div class="member-actions d-flex align-center ga-1 ms-auto">
        <v-btn
          icon="mdi-email-outline"
          variant="flat"
          color="background"
          size="small"
          :style="{ color: 'rgb(var(--v-theme-darkfiltersbackground))' }"
        />

        <v-btn
          icon="mdi-dots-vertical"
          variant="flat"
          color="background"
          size="small"
          :style="{ color: 'rgb(var(--v-theme-darkfiltersbackground))' }"
        />
      </div>
    </v-card-text>
  </v-card>
</template>

<style scoped>
.member-card {
  width: 100%;
}

.member-info {
  min-width: 0;
  flex: 1;
  color: rgb(var(--v-theme-darkfiltersbackground));
  overflow: hidden;
}

.member-name,
.member-username {
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.member-name {
  font-weight: 500;
}

.member-username {
  font-size: 0.8rem;
  opacity: 0.75;
}

.member-actions {
  flex-shrink: 0;
}
</style>
