import type { Monaco } from '@monaco-editor/react';

export function defineOptisqlTheme(monaco: Monaco): void {
  monaco.editor.defineTheme('optisql-dark', {
    base: 'vs-dark',
    inherit: true,
    rules: [
      { token: 'comment', foreground: '64748b', fontStyle: 'italic' },
      { token: 'keyword', foreground: '7dd3fc', fontStyle: 'bold' },
      { token: 'string', foreground: '86efac' },
      { token: 'number', foreground: 'fcd34d' },
      { token: 'operator', foreground: '94a3b8' },
      { token: 'identifier', foreground: 'e2e8f0' },
    ],
    colors: {
      'editor.background': '#151b23',
      'editor.foreground': '#e2e8f0',
      'editor.lineHighlightBackground': '#1c2430',
      'editor.selectionBackground': '#1e3a5f',
      'editor.inactiveSelectionBackground': '#1e3a5f80',
      'editorLineNumber.foreground': '#64748b',
      'editorLineNumber.activeForeground': '#94a3b8',
      'editorCursor.foreground': '#22d3ee',
      'editorIndentGuide.background': '#2a3441',
      'editorIndentGuide.activeBackground': '#3b4a5c',
      'editorWidget.background': '#151b23',
      'editorWidget.border': '#2a3441',
      'editorSuggestWidget.background': '#151b23',
      'editorSuggestWidget.border': '#2a3441',
      'scrollbarSlider.background': '#2a344180',
      'scrollbarSlider.hoverBackground': '#3b4a5c',
    },
  });
}
