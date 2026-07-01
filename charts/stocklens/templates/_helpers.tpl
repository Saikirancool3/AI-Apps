{{- define "stocklens.fullname" -}}
{{ .Release.Name }}
{{- end -}}

{{- define "stocklens.labels" -}}
app.kubernetes.io/part-of: stocklens
app.kubernetes.io/managed-by: {{ .Release.Service }}
{{- end -}}
