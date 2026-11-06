export type DisplayTimeFormat =
    | 'yyyy-MM-dd HH:mm:ss'
    | 'yyyy-MM-dd'
    | 'yyyy-MM'
    | 'HH:mm'
    | 'yyyy-MM-dd HH:mm'

interface DateTimeParts {
    year: number
    month: number
    day: number
    hour: number
    minute: number
    second: number
}

function pad(value: number, length = 2) {
    return String(value).padStart(length, '0')
}

function partsFromDate(value: Date): DateTimeParts | null {
    if (Number.isNaN(value.getTime())) {
        return null
    }
    return {
        year: value.getFullYear(),
        month: value.getMonth() + 1,
        day: value.getDate(),
        hour: value.getHours(),
        minute: value.getMinutes(),
        second: value.getSeconds()
    }
}

function parseDateTime(value: unknown): DateTimeParts | null {
    if (value instanceof Date) {
        return partsFromDate(value)
    }
    if (typeof value === 'number') {
        const timestamp = Math.abs(value) < 1_000_000_000_000 ? value * 1000 : value
        return partsFromDate(new Date(timestamp))
    }

    const text = String(value ?? '').trim()
    if (!text) {
        return null
    }

    const timeMatch = text.match(/^(\d{1,2}):(\d{2})(?::(\d{2}))?$/)
    if (timeMatch) {
        return {
            year: 0,
            month: 1,
            day: 1,
            hour: Number(timeMatch[1]),
            minute: Number(timeMatch[2]),
            second: Number(timeMatch[3] || 0)
        }
    }

    const dateMatch = text.match(
        /^(\d{4})-(\d{1,2})(?:-(\d{1,2}))?(?:[T\s](\d{1,2}):(\d{2})(?::(\d{2})(?:\.\d+)?)?)?(?:Z|[+-]\d{2}:?\d{2})?$/
    )
    if (dateMatch) {
        return {
            year: Number(dateMatch[1]),
            month: Number(dateMatch[2]),
            day: Number(dateMatch[3] || 1),
            hour: Number(dateMatch[4] || 0),
            minute: Number(dateMatch[5] || 0),
            second: Number(dateMatch[6] || 0)
        }
    }

    return partsFromDate(new Date(text))
}

export function formatDisplayTime(
    value: unknown,
    format: DisplayTimeFormat = 'yyyy-MM-dd HH:mm:ss',
    fallback = '-'
) {
    const parts = parseDateTime(value)
    if (!parts) {
        return fallback
    }

    const year = pad(parts.year, 4)
    const month = pad(parts.month)
    const day = pad(parts.day)
    const hour = pad(parts.hour)
    const minute = pad(parts.minute)
    const second = pad(parts.second)

    if (format === 'yyyy-MM') {
        return `${year}-${month}`
    }
    if (format === 'yyyy-MM-dd') {
        return `${year}-${month}-${day}`
    }
    if (format === 'HH:mm') {
        return `${hour}:${minute}`
    }
    if (format === 'yyyy-MM-dd HH:mm') {
        return `${year}-${month}-${day} ${hour}:${minute}`
    }
    return `${year}-${month}-${day} ${hour}:${minute}:${second}`
}
