export interface CsvColumn<T> {
    label: string
    value: keyof T | ((row: T) => unknown)
}

function escapeCsvValue(value: unknown) {
    const text = String(value ?? '')
    if (/[",\r\n]/.test(text)) {
        return `"${text.replace(/"/g, '""')}"`
    }
    return text
}

export function exportCsv<T>(filename: string, columns: CsvColumn<T>[], rows: T[]) {
    const header = columns.map((column) => escapeCsvValue(column.label)).join(',')
    const lines = rows.map((row) =>
        columns
            .map((column) => {
                const rawValue =
                    typeof column.value === 'function'
                        ? column.value(row)
                        : row[column.value]
                return escapeCsvValue(rawValue)
            })
            .join(',')
    )

    const csvContent = [header, ...lines].join('\r\n')
    const blob = new Blob([`\uFEFF${csvContent}`], {type: 'text/csv;charset=utf-8;'})

    if (typeof window === 'undefined' || typeof document === 'undefined') {
        return
    }

    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = filename
    link.click()
    URL.revokeObjectURL(url)
}
