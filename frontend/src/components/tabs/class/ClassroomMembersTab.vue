<script setup lang="ts">
import { computed, inject, ref, watch } from 'vue'
import { useRoute } from "vue-router";
import { ROLES } from "@/constants/roles.ts";
import { API_PATHS } from "@/constants/apiPaths.ts";
import { MESSAGES } from "@/constants/messages.ts";
import ClassroomMemberCard from "@/components/cards/ClassroomMemberCard.vue";
import api from "@/services/api.ts";
import axios from "axios";

import type { Ref } from 'vue'
import type { DetailedClassroom } from '@/types/DetailedClassroom.ts'
import type { DetailedClassroomMembers } from "@/types/ClassroomMembers.ts";
import type { SnackbarType } from "@/types/Snackbar.ts";

const classroom = inject<Ref<DetailedClassroom | null>>('classroom')

const members = ref<DetailedClassroomMembers | null>(null)
const loading = ref(false)

const showSnackbar = inject<
  (message: string, type?: SnackbarType) => void
>('showSnackbar')

const roleGroups = computed(() => {
  if (!members.value) return []

  return Object.values(ROLES).map(role => ({
    ...role,
    members: members.value?.members?.[role.code] ?? [],
  }))
})

const fetchClassroomMembers = async (classroomId: string) => {
  loading.value = true

  try {
    const response = await api.get<DetailedClassroomMembers>(
      `${API_PATHS.CLASSROOMS.BASE}/${classroomId}/members`
    )

    members.value = response.data
  } catch (error) {
    if (axios.isAxiosError(error)) {
      showSnackbar?.(
        error.response?.data?.message ?? MESSAGES.CLASSROOM.GET_MEMBERS_ERROR,
        'error'
      )
    } else {
      showSnackbar?.(MESSAGES.CLASSROOM.GET_MEMBERS_ERROR, 'error')
    }
  } finally {
    loading.value = false
  }
}

const route = useRoute()
watch(
  () => route.params.classroomId,
  classroomId => {
    if (typeof classroomId === 'string') {
      fetchClassroomMembers(classroomId)
    }
  },
  { immediate: true }
)
</script>

<template>
  <div v-if="loading">
    <v-progress-linear indeterminate />
  </div>

  <div v-else-if="members" class="members-groups">
    <template
      v-for="group in roleGroups"
      :key="group.code"
    >
      <section
        v-if="group.members.length > 0"
        class="members-group"
      >
        <div
          class="group-tab"
          :style="{
            backgroundColor: classroom?.colorHexCode,
            color: classroom?.textHexCode,
          }"
        >
          {{ group.titlePlural }}
        </div>

        <div class="group-members">
          <div class="group-members px-3">
            <ClassroomMemberCard
              v-for="member in group.members"
              :key="member.membershipId"
              :member="member"
            />
          </div>
        </div>
      </section>
    </template>
  </div>
</template>

<style scoped>
.members-groups {
  display: flex;
  flex-direction: column;
  gap: 28px;
}

.members-group {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.group-tab {
  position: relative;
  align-self: flex-start;

  min-width: 150px;
  padding: 8px 36px 8px 18px;

  font-weight: 500;
  border-radius: 12px 4px 4px 12px;

  clip-path: polygon(
    0 0,
    100% 0,
    88% 50%,
    100% 100%,
    0 100%
  );
}

@media (min-width: 800px) {
  .group-tab {
    font-size: 18px;
  }
}

.group-members {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
</style>
