import {request} from './request'

export type PlanPeriodUnit = 'DAY' | 'WEEK' | 'MONTH' | 'YEAR'

export interface PlanPeriodConfig {
    startDate: string | null
    frozenDuration: number | null
    frozenUnit: PlanPeriodUnit | null
    outlookDuration: number | null
    outlookUnit: PlanPeriodUnit | null
    remark?: string | null
    expectedUpdateTime?: string | null
}

export interface PlanPeriodView extends PlanPeriodConfig {
    frozenStartDate: string | null
    frozenEndDate: string | null
    outlookStartDate: string
    endDate: string
    frozenDays: number
    outlookDays: number
    totalDays: number
    updateBy?: string | null
    updateTime?: string | null
}

export function getCurrentPlanPeriod() {
    return request<{data: PlanPeriodView | null}>({path: '/basic-data/planPeriod/current', showError: false})
}

export function previewPlanPeriod(config: PlanPeriodConfig) {
    return request<{data: PlanPeriodView}>({path: '/basic-data/planPeriod/preview', method: 'POST',
        body: JSON.stringify(config), showError: false})
}

export function savePlanPeriod(config: PlanPeriodConfig) {
    return request<{data: PlanPeriodView}>({path: '/basic-data/planPeriod/save', method: 'PUT',
        body: JSON.stringify(config), showError: false})
}
