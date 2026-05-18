import { loader } from '@monaco-editor/react';
import * as monaco from 'monaco-editor';

import editorWorker from 'monaco-editor/esm/vs/editor/editor.worker?worker';

/**
 * Bundles Monaco workers locally (Vite) instead of loading from a CDN.
 */
(globalThis as typeof globalThis & { MonacoEnvironment?: { getWorker: () => Worker } }).MonacoEnvironment =
  {
    getWorker() {
      return new editorWorker();
    },
  };

loader.config({ monaco });
