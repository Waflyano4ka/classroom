<script setup lang="ts">
import { inject, ref, shallowRef } from "vue";
import { classNameRule, inviteCodeRule } from "@/utils/validation.ts";
import { getInviteCode } from "@/services/classroomInviteCode.ts";
import { MESSAGES } from "@/constants/messages.ts";
import axios from "axios";

import type { DetailedClassroom } from '@/types/DetailedClassroom.ts'
import type { SnackbarType } from "@/types/Snackbar.ts";
import ClassCardPreview from "@/components/cards/ClassCardPreview.vue";
import CustomColorPicker from "@/components/pickers/CustomColorPicker.vue";
import type {ClassroomColor} from "@/types/ClassroomColor.ts";

const props = defineProps<{
  classroom: DetailedClassroom
}>()

const dialog = shallowRef(false)
const loading = ref(false)
const loadingCode = ref(false)

const form = ref({
  name: props.classroom.name,
  colorId: props.classroom.colorId,
  inviteCode: props.classroom.inviteCode,
  color: {
    id: props.classroom.colorId,
    code: '',
    name: '',
    hexCode: props.classroom.colorHexCode,
    textHexCode: props.classroom.textHexCode,
  } as ClassroomColor,
})

const resetForm = () => {
  form.value = {
    name: props.classroom.name,
    colorId: props.classroom.colorId,
    inviteCode: props.classroom.inviteCode,
    color: {
      id: props.classroom.colorId,
      code: '',
      name: '',
      hexCode: props.classroom.colorHexCode,
      textHexCode: props.classroom.textHexCode,
    } as ClassroomColor,
  }
}

const showSnackbar = inject<
  (message: string, type?: SnackbarType) => void
>('showSnackbar')

async function generateInviteCode() {
  loadingCode.value = true
  try {
    form.value.inviteCode = await getInviteCode()
  } catch (error) {
    if (axios.isAxiosError(error)) {
      showSnackbar?.(
        error.response?.data?.message ?? MESSAGES.CLASSROOM.GENERATE_INVITE_ERROR,
        'error'
      )
    } else {
      showSnackbar?.(MESSAGES.CLASSROOM.GENERATE_INVITE_ERROR, 'error')
    }
  } finally {
    loadingCode.value = false
  }
}
</script>

<template>
  <div class="text-center edit-class-wrapper">
    <v-dialog
      v-model="dialog"
      max-width="1200"
      width="90%"
      content-class="settings-dialog"
    >
      <template #activator="{ props: activatorProps }">
        <v-btn
          variant="flat"
          rounded="pill"
          :color="classroom?.textHexCode"
          :style="{ color: classroom?.colorHexCode }"
          size="large"
          class="settings-btn"
          v-bind="activatorProps"
        >
          Настройки
        </v-btn>
      </template>

      <template #default="{ isActive }">
        <v-card class="pa-4 text-darkprimary" color="background">
          <div class="d-flex align-center justify-space-between mb-2">
            <h1 class="text-h5 font-weight-bold mt-0 mb-0">
              Редактировать класс
            </h1>

            <v-btn
              icon
              variant="text"
              @click="isActive.value = false"
            >
              <v-icon size="32">mdi-close-circle</v-icon>
            </v-btn>
          </div>
          <v-form ref="formRef" class="flex-grow-1 overflow-y-auto px-2 pt-2 thin-scroll">
            <v-text-field
              v-model="form.name"
              label="Название класса"
              variant="outlined"
              color="primary"
              base-color="darkprimary"
              rounded="lg"
              class="mb-1"
              :rules="[classNameRule]"
            />
            <v-text-field
              v-model="form.inviteCode"
              label="Код подключения"
              variant="outlined"
              color="primary"
              base-color="darkprimary"
              rounded="lg"
              readonly
              class="mb-1"
              :loading="loadingCode"
              append-inner-icon="mdi-refresh"
              :rules="[inviteCodeRule]"
              @click:append-inner="generateInviteCode"
            />
            <v-row align="stretch">
              <v-col cols="12" md="6">
                <div class="preview-wrapper pa-3 rounded-lg bg-accentbackground">
                  <class-card-preview
                    class="preview-card"
                    :title="form.name || 'Название класса'"
                    :last-name="classroom.lastName"
                    :first-name="classroom.firstName"
                    :middle-name="classroom.middleName"
                    :username="classroom.username"
                    :header-color="form.color?.hexCode"
                    :text-color="form.color?.textHexCode"
                  />
                </div>
              </v-col>

              <v-col cols="12" md="6">
                <div class="pa-3">
                  <custom-color-picker v-model="form.color" />
                </div>
              </v-col>
            </v-row>
          </v-form>
          <v-toolbar density="compact" color="transparent" class="flex-shrink-0 pa-0 mt-2">
            <v-spacer />
            <v-btn
              variant="tonal"
              size="large"
              rounded="lg"
              class="text-none me-2"
              @click="resetForm"
            >
              Сбросить
            </v-btn>
            <v-btn
              color="primary"
              variant="flat"
              size="large"
              rounded="lg"
              class="text-background font-weight-bold text-none me-0"
              prepend-icon="mdi-content-save"
              :loading="loading"
            >
              Сохранить
            </v-btn>
          </v-toolbar>
        </v-card>
      </template>
    </v-dialog>
  </div>
</template>

<style scoped>
.settings-btn {
  font-size: 18px;
}

.thin-scroll {
  max-height: 60vh;
  overflow-y: auto;
  line-height: 1.6;
  scrollbar-width: thin;
  scrollbar-color: #356859 transparent;
}

:deep(.settings-dialog) {
  margin: 24px !important;
  height: 90vh !important;
  max-height: 720px !important;
}

:deep(.settings-dialog .v-card) {
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.edit-class-wrapper {
  display: flex;
  align-items: center;
  width: fit-content;
}

.preview-wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100%;
}

.preview-card {
  width: 100%;
  max-width: 360px;
  flex-grow: 0;
  flex-shrink: 0;
}

@media (max-width: 800px) {
  .edit-class-wrapper {
    width: 100%;
  }
}
</style>
