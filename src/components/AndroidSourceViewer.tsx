import React, { useMemo, useState } from 'react';
import { ArrowLeft, Check, Copy, FileCode2 } from 'lucide-react';

// Dynamically import actual Android Studio project files as raw text via Vite glob
const rawAndroidFiles = import.meta.glob(
  [
    '/settings.gradle.kts',
    '/build.gradle.kts',
    '/gradle.properties',
    '/README.md',
    '/gradle/wrapper/gradle-wrapper.properties',
    '/app/build.gradle.kts',
    '/app/proguard-rules.pro',
    '/app/src/main/AndroidManifest.xml',
    '/app/src/main/res/**/*.xml',
    '/app/src/main/java/**/*.kt',
  ],
  { query: '?raw', import: 'default', eager: true }
) as Record<string, string>;

interface AndroidSourceViewerProps {
  onBack: () => void;
}

export const AndroidSourceViewer: React.FC<AndroidSourceViewerProps> = ({ onBack }) => {
  const filePaths = useMemo(
    () =>
      Object.keys(rawAndroidFiles)
        .map((p) => (p.startsWith('/') ? p.slice(1) : p))
        .sort((a, b) => {
          const score = (x: string) =>
            x === 'README.md' ? 0 : x.endsWith('.kts') || x.endsWith('.properties') ? 1 : x.includes('MainActivity') ? 2 : 3;
          return score(a) - score(b) || a.localeCompare(b);
        }),
    []
  );

  const [selectedPath, setSelectedPath] = useState<string>(filePaths[0] ?? '');
  const [copied, setCopied] = useState(false);

  const content = selectedPath ? rawAndroidFiles[`/${selectedPath}`] ?? '' : '';

  const handleCopy = async () => {
    try {
      await navigator.clipboard.writeText(content);
      setCopied(true);
      setTimeout(() => setCopied(false), 1800);
    } catch {
      setCopied(false);
    }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 py-6">
      <div className="flex items-center justify-between gap-4 mb-5">
        <div className="flex items-center gap-3">
          <button
            type="button"
            onClick={onBack}
            aria-label="Quay lại"
            className="w-11 h-11 rounded-xl bg-white border border-[#eadcc9] flex items-center justify-center text-[#2e2118] hover:bg-[#f5ece0] transition-colors shrink-0"
          >
            <ArrowLeft className="w-5 h-5" />
          </button>
          <div>
            <h1 className="text-xl sm:text-2xl font-bold text-[#2e2118]">
              Mã nguồn Android (Kotlin & Jetpack Compose)
            </h1>
            <p className="text-xs text-[#756050] tabular-nums">
              {filePaths.length} tệp tiêu chuẩn Android Studio · Package com.bossdoihoc.app
            </p>
          </div>
        </div>
      </div>

      <div className="grid lg:grid-cols-12 gap-4 items-stretch min-h-[580px]">
        {/* File Tree */}
        <aside className="lg:col-span-4 bg-white border border-[#eadcc9] rounded-2xl p-3 overflow-y-auto max-h-[640px]">
          <p className="px-2 pb-2 text-xs font-semibold text-[#756050] border-b border-[#f0e4d4]">
            Cấu trúc dự án
          </p>
          <div className="mt-2 space-y-1">
            {filePaths.map((path) => {
              const active = path === selectedPath;
              const shortName = path.split('/').pop() ?? path;
              const dir = path.includes('/') ? path.slice(0, path.lastIndexOf('/')) : 'Thư mục gốc';
              return (
                <button
                  key={path}
                  type="button"
                  onClick={() => {
                    setSelectedPath(path);
                    setCopied(false);
                  }}
                  className={`w-full text-left px-3 py-2 rounded-xl transition-colors flex items-start gap-2.5 ${
                    active ? 'bg-[#ffefe0] text-[#2e2118]' : 'hover:bg-[#faf4ec] text-[#5a4638]'
                  }`}
                >
                  <FileCode2 className={`w-4 h-4 mt-0.5 shrink-0 ${active ? 'text-[#d97724]' : 'text-[#9b8a7b]'}`} />
                  <div className="min-w-0">
                    <div className="text-sm font-semibold truncate">{shortName}</div>
                    <div className="text-[11px] text-[#8d7968] truncate font-mono">{dir}</div>
                  </div>
                </button>
              );
            })}
          </div>
        </aside>

        {/* Code Content */}
        <section className="lg:col-span-8 bg-[#241b15] text-[#f6ede3] rounded-2xl border border-[#3d2e24] flex flex-col overflow-hidden max-h-[640px]">
          <div className="px-4 py-3 bg-[#2f231b] border-b border-[#403025] flex items-center justify-between gap-3">
            <span className="text-xs font-mono text-[#e8d5c2] truncate">{selectedPath}</span>
            <button
              type="button"
              onClick={handleCopy}
              className="px-3 py-1.5 rounded-lg bg-[#423227] hover:bg-[#523f32] text-xs font-semibold text-[#fdf4ea] flex items-center gap-1.5 transition-colors whitespace-nowrap shrink-0"
            >
              {copied ? <Check className="w-3.5 h-3.5 text-[#6ee7b7]" /> : <Copy className="w-3.5 h-3.5" />}
              <span>{copied ? 'Đã sao chép' : 'Sao chép'}</span>
            </button>
          </div>
          <pre className="flex-1 overflow-auto p-4 text-xs leading-relaxed font-mono whitespace-pre">
            <code>{content}</code>
          </pre>
        </section>
      </div>
    </div>
  );
};
