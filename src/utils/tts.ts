export function speakChinese(text: string): { ok: boolean; message?: string } {
  if (typeof window === 'undefined' || !('speechSynthesis' in window)) {
    return {
      ok: false,
      message: 'Trình duyệt này chưa hỗ trợ phát âm tự động (Web Speech API).',
    };
  }
  try {
    window.speechSynthesis.cancel();
    const utterance = new SpeechSynthesisUtterance(text);
    utterance.lang = 'zh-CN';
    utterance.rate = 0.88;
    const voices = window.speechSynthesis.getVoices();
    const zhVoice = voices.find((v) => v.lang.toLowerCase().startsWith('zh'));
    if (zhVoice) {
      utterance.voice = zhVoice;
    }
    window.speechSynthesis.speak(utterance);
    return { ok: true };
  } catch {
    return {
      ok: false,
      message: 'Không thể phát âm lúc này.',
    };
  }
}
