import type { Monaco } from '@monaco-editor/react';
import type { editor } from 'monaco-editor';
import { format } from 'sql-formatter';

export function registerSqlFormatting(monaco: Monaco): void {
  monaco.languages.registerDocumentFormattingEditProvider('sql', {
    displayName: 'OptiSQL SQL Formatter',
    provideDocumentFormattingEdits(model: editor.ITextModel) {
      try {
        const formatted = format(model.getValue(), {
          language: 'postgresql',
          tabWidth: 2,
          keywordCase: 'upper',
        });
        return [
          {
            range: model.getFullModelRange(),
            text: formatted,
          },
        ];
      } catch {
        return [];
      }
    },
  });
}

export function formatSqlDocument(editorInstance: editor.IStandaloneCodeEditor): void {
  void editorInstance.getAction('editor.action.formatDocument')?.run();
}
