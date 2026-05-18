import Editor, { type BeforeMount, type OnMount } from '@monaco-editor/react';
import type { editor } from 'monaco-editor';
import { Code2 } from 'lucide-react';
import { useCallback, useRef, useState } from 'react';
import { SQL_EDITOR_OPTIONS, SQL_EDITOR_THEME } from '@/lib/monaco/editorOptions';
import { formatSqlDocument, registerSqlFormatting } from '@/lib/monaco/sqlFormatting';
import { defineOptisqlTheme } from '@/lib/monaco/theme';
import './queryEditor.css';

export interface QueryEditorProps {
  value: string;
  onChange: (value: string) => void;
  disabled?: boolean;
  placeholder?: string;
}

export function QueryEditor({
  value,
  onChange,
  disabled = false,
  placeholder = 'SELECT id, name, email FROM users WHERE active = true;',
}: QueryEditorProps) {
  const editorRef = useRef<editor.IStandaloneCodeEditor | null>(null);
  const [isFocused, setIsFocused] = useState(false);

  const handleBeforeMount: BeforeMount = useCallback((monaco) => {
    defineOptisqlTheme(monaco);
  }, []);

  const handleMount: OnMount = useCallback((editorInstance, monaco) => {
    editorRef.current = editorInstance;
    registerSqlFormatting(monaco);

    editorInstance.addCommand(monaco.KeyMod.Shift | monaco.KeyMod.Alt | monaco.KeyCode.KeyF, () => {
      formatSqlDocument(editorInstance);
    });

    editorInstance.onDidFocusEditorText(() => setIsFocused(true));
    editorInstance.onDidBlurEditorText(() => setIsFocused(false));
  }, []);

  const showPlaceholder = !value.trim() && !isFocused;

  return (
    <div className="card overflow-hidden query-editor">
      <div className="flex items-center justify-between gap-2 border-b border-surface-border bg-surface-overlay px-4 py-2.5">
        <div className="flex items-center gap-2">
          <Code2 className="h-4 w-4 text-accent" />
          <span className="text-sm font-medium text-slate-300">SQL Editor</span>
        </div>
        <span className="hidden text-xs text-slate-500 sm:inline">Shift+Alt+F to format</span>
      </div>

      <div className="query-editor__surface bg-surface-raised">
        {showPlaceholder && (
          <div className="query-editor__placeholder" aria-hidden>
            {placeholder}
          </div>
        )}
        <Editor
          height="100%"
          language="sql"
          theme={SQL_EDITOR_THEME}
          value={value}
          onChange={(next) => onChange(next ?? '')}
          beforeMount={handleBeforeMount}
          options={{
            ...SQL_EDITOR_OPTIONS,
            readOnly: disabled,
          }}
          onMount={handleMount}
          loading={<div className="query-editor__loading">Loading SQL editor…</div>}
        />
      </div>
    </div>
  );
}
