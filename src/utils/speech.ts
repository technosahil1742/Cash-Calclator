import { numberToWordsEnglish, numberToWordsHindi } from './formatters';

export function speakAmount(amount: number, language: 'hi-IN' | 'en-IN' | 'en-US' = 'hi-IN'): boolean {
  if (typeof window === 'undefined' || !('speechSynthesis' in window)) {
    console.warn('Speech synthesis is not supported in this browser.');
    return false;
  }

  try {
    window.speechSynthesis.cancel(); // Stop any ongoing speech

    let textToSpeak = '';
    if (language.startsWith('hi')) {
      textToSpeak = numberToWordsHindi(amount);
    } else {
      textToSpeak = numberToWordsEnglish(amount);
    }

    if (!textToSpeak) return false;

    const utterance = new SpeechSynthesisUtterance(textToSpeak);
    utterance.lang = language;
    utterance.rate = 0.9; // Slightly calmer pace for clarity
    utterance.pitch = 1.0;

    // Pick best matching voice if available
    const voices = window.speechSynthesis.getVoices();
    const voice = voices.find(v => v.lang === language || v.lang.startsWith(language.split('-')[0]));
    if (voice) {
      utterance.voice = voice;
    }

    window.speechSynthesis.speak(utterance);
    return true;
  } catch (err) {
    console.error('Failed to speak amount:', err);
    return false;
  }
}
