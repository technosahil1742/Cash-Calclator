import React, { useState, useEffect } from 'react';
import { 
  Delete, 
  RotateCcw, 
  Copy, 
  Trash2, 
  History, 
  Volume2, 
  Check, 
  CornerDownLeft 
} from 'lucide-react';
import { getCalcHistory, saveCalcHistory } from '../utils/storage';
import { formatIndianCurrency, numberToWordsEnglish, numberToWordsHindi } from '../utils/formatters';
import { speakAmount } from '../utils/speech';

interface CalcScreenProps {
  voiceLanguage: 'hi-IN' | 'en-IN' | 'en-US';
  onSuccessMessage: (msg: string) => void;
}

export const CalcScreen: React.FC<CalcScreenProps> = ({
  voiceLanguage,
  onSuccessMessage
}) => {
  const [expression, setExpression] = useState<string>('');
  const [result, setResult] = useState<string>('0');
  const [history, setHistory] = useState<string[]>([]);
  const [memory, setMemory] = useState<number>(0);
  const [copied, setCopied] = useState<boolean>(false);
  const [showHistory, setShowHistory] = useState<boolean>(false);

  useEffect(() => {
    setHistory(getCalcHistory());
  }, []);

  // Safe mathematical evaluation
  const safeEvaluate = (expr: string): string => {
    try {
      if (!expr || expr.trim() === '') return '0';
      
      // Clean operators: replace ÷ with / and × with *
      let sanitized = expr
        .replace(/×/g, '*')
        .replace(/÷/g, '/')
        .replace(/%/g, '/100');

      // Check allowed characters only
      if (!/^[0-9+\-*/.() ]+$/.test(sanitized)) {
        return 'Error';
      }

      // Avoid dangerous eval by Function with strict sanitization
      // eslint-disable-next-line no-new-func
      const evalFn = new Function(`'use strict'; return (${sanitized});`);
      const val = evalFn();

      if (val === Infinity || val === -Infinity || isNaN(val)) {
        return 'Error';
      }

      // Round to 8 decimals to avoid float quirks
      const rounded = Math.round(val * 100000000) / 100000000;
      return rounded.toString();
    } catch {
      return '';
    }
  };

  const handleInput = (char: string) => {
    if (expression === '' && ['+', '×', '÷', '%'].includes(char)) {
      if (result !== '0' && result !== 'Error') {
        setExpression(result + char);
        return;
      }
    }

    const next = expression + char;
    setExpression(next);
    const live = safeEvaluate(next);
    if (live && live !== 'Error') {
      setResult(live);
    }
  };

  const handleClear = () => {
    setExpression('');
    setResult('0');
  };

  const handleBackspace = () => {
    const next = expression.slice(0, -1);
    setExpression(next);
    if (next === '') {
      setResult('0');
    } else {
      const live = safeEvaluate(next);
      if (live && live !== 'Error') {
        setResult(live);
      }
    }
  };

  const handleCalculate = () => {
    if (!expression) return;
    const finalVal = safeEvaluate(expression);
    if (finalVal && finalVal !== 'Error') {
      setResult(finalVal);
      const record = `${expression} = ${finalVal}`;
      const newHist = [record, ...history.filter(h => h !== record)].slice(0, 40);
      setHistory(newHist);
      saveCalcHistory(newHist);
      setExpression(finalVal);
    } else {
      setResult('Error');
    }
  };

  const handleCopy = async () => {
    try {
      await navigator.clipboard.writeText(result);
      setCopied(true);
      onSuccessMessage(`Copied ${result} to clipboard!`);
      setTimeout(() => setCopied(false), 2000);
    } catch {
      onSuccessMessage(`Result: ${result}`);
    }
  };

  const handleSpeakResult = () => {
    const num = parseFloat(result);
    if (!isNaN(num)) {
      speakAmount(num, voiceLanguage);
    }
  };

  const handleClearHistory = () => {
    if (confirm('Clear calculator history?')) {
      setHistory([]);
      saveCalcHistory([]);
      onSuccessMessage('Calculator history cleared');
    }
  };

  const handleReuseHistory = (item: string) => {
    const parts = item.split('=');
    if (parts.length === 2) {
      setExpression(parts[0].trim());
      setResult(parts[1].trim());
      setShowHistory(false);
    }
  };

  const numResult = parseFloat(result);

  return (
    <div className="max-w-sm mx-auto pb-20 pt-1">
      {/* Display Screen */}
      <div className="bg-slate-950 border border-slate-800 rounded-2xl p-3 sm:p-4 shadow-xl mb-2.5 relative overflow-hidden">
        <div className="flex items-center justify-between text-xs text-slate-400 mb-0.5">
          <div className="flex items-center gap-1 font-mono">
            {memory !== 0 && (
              <span className="bg-emerald-950 text-emerald-300 px-1.5 py-0.2 rounded border border-emerald-700/50 text-[9px] font-bold">
                M = {memory}
              </span>
            )}
            <span className="text-[10px] text-slate-400">CALCULATOR</span>
          </div>

          <div className="flex items-center gap-1">
            <button
              onClick={() => setShowHistory(!showHistory)}
              className={`p-1 rounded-md border transition-colors ${
                showHistory 
                  ? 'bg-amber-500/20 border-amber-500/50 text-amber-300' 
                  : 'bg-slate-900 border-slate-700 text-slate-400 hover:text-white'
              }`}
              title="Toggle History"
            >
              <History className="w-3.5 h-3.5" />
            </button>
            <button
              onClick={handleSpeakResult}
              className="p-1 rounded-md bg-slate-900 border border-slate-700 text-slate-400 hover:text-amber-300 transition-colors"
              title="Speak Result"
            >
              <Volume2 className="w-3.5 h-3.5" />
            </button>
            <button
              onClick={handleCopy}
              className="p-1 rounded-md bg-slate-900 border border-slate-700 text-slate-400 hover:text-white transition-colors"
              title="Copy Result"
            >
              {copied ? <Check className="w-3.5 h-3.5 text-emerald-400" /> : <Copy className="w-3.5 h-3.5" />}
            </button>
          </div>
        </div>

        {/* Expression string */}
        <div className="h-5 text-right font-mono text-xs sm:text-sm text-slate-400 overflow-x-auto whitespace-nowrap scrollbar-none">
          {expression || '0'}
        </div>

        {/* Result string */}
        <div className="text-right font-mono font-black text-2xl sm:text-3xl text-amber-300 tracking-tight select-all my-0.5 overflow-x-auto whitespace-nowrap scrollbar-none">
          {result}
        </div>

        {/* Number to words preview */}
        {!isNaN(numResult) && numResult !== 0 && (
          <div className="text-[10px] font-medium text-emerald-400/90 text-right truncate border-t border-slate-800/80 pt-1 mt-0.5">
            {numberToWordsEnglish(numResult)}
          </div>
        )}
      </div>

      {/* History Drawer if toggled */}
      {showHistory && (
        <div className="bg-slate-900 border border-slate-800 rounded-xl p-2 mb-2.5 shadow-lg animate-in slide-in-from-top-2 duration-200">
          <div className="flex items-center justify-between text-[11px] font-bold text-slate-400 uppercase mb-1.5 px-0.5">
            <span>Calculation History</span>
            <button
              onClick={handleClearHistory}
              disabled={history.length === 0}
              className="text-rose-400 hover:text-rose-300 disabled:opacity-30 text-[10px] flex items-center gap-0.5"
            >
              <Trash2 className="w-2.5 h-2.5" /> Clear
            </button>
          </div>
          <div className="max-h-32 overflow-y-auto space-y-1 pr-0.5">
            {history.length === 0 ? (
              <div className="text-center py-2 text-[11px] text-slate-500">No past calculations</div>
            ) : (
              history.map((h, i) => (
                <div
                  key={i}
                  onClick={() => handleReuseHistory(h)}
                  className="flex items-center justify-between p-1.5 rounded-lg bg-slate-800/60 hover:bg-slate-800 cursor-pointer text-xs font-mono border border-slate-700/50 transition-colors"
                >
                  <span className="text-slate-300 truncate">{h}</span>
                  <CornerDownLeft className="w-3 h-3 text-emerald-400 flex-shrink-0" />
                </div>
              ))
            )}
          </div>
        </div>
      )}

      {/* Memory Row */}
      <div className="grid grid-cols-4 gap-1.5 mb-2">
        <button
          onClick={() => setMemory(0)}
          className="py-1 text-[11px] font-bold font-mono rounded-lg bg-slate-850 hover:bg-slate-800 text-slate-400 border border-slate-700/60"
        >
          MC
        </button>
        <button
          onClick={() => {
            if (memory !== 0) {
              setExpression(prev => prev + memory.toString());
              setResult(memory.toString());
            }
          }}
          className="py-1 text-[11px] font-bold font-mono rounded-lg bg-slate-850 hover:bg-slate-800 text-slate-400 border border-slate-700/60"
        >
          MR
        </button>
        <button
          onClick={() => {
            const val = parseFloat(result) || 0;
            setMemory(prev => prev + val);
            onSuccessMessage(`M+ added ${val}`);
          }}
          className="py-1 text-[11px] font-bold font-mono rounded-lg bg-slate-850 hover:bg-slate-800 text-emerald-400 border border-slate-700/60"
        >
          M+
        </button>
        <button
          onClick={() => {
            const val = parseFloat(result) || 0;
            setMemory(prev => prev - val);
            onSuccessMessage(`M- subtracted ${val}`);
          }}
          className="py-1 text-[11px] font-bold font-mono rounded-lg bg-slate-850 hover:bg-slate-800 text-rose-400 border border-slate-700/60"
        >
          M-
        </button>
      </div>

      {/* Keypad Grid */}
      <div className="grid grid-cols-4 gap-1.5 select-none">
        {/* Row 1 */}
        <button
          onClick={handleClear}
          className="h-11 sm:h-13 rounded-xl bg-rose-950/60 hover:bg-rose-900/80 active:scale-95 text-rose-300 font-extrabold text-base border border-rose-800/50 transition-all flex items-center justify-center"
        >
          AC
        </button>
        <button
          onClick={handleBackspace}
          className="h-11 sm:h-13 rounded-xl bg-slate-800 hover:bg-slate-700 active:scale-95 text-slate-200 font-bold text-sm border border-slate-700 transition-all flex items-center justify-center"
        >
          <Delete className="w-4 h-4" />
        </button>
        <button
          onClick={() => handleInput('%')}
          className="h-11 sm:h-13 rounded-xl bg-slate-800 hover:bg-slate-700 active:scale-95 text-emerald-400 font-bold text-base border border-slate-700 transition-all flex items-center justify-center font-mono"
        >
          %
        </button>
        <button
          onClick={() => handleInput('÷')}
          className="h-11 sm:h-13 rounded-xl bg-emerald-900/70 hover:bg-emerald-800 active:scale-95 text-emerald-200 font-bold text-xl border border-emerald-700/60 transition-all flex items-center justify-center font-mono shadow-xs"
        >
          ÷
        </button>

        {/* Row 2 */}
        <button
          onClick={() => handleInput('7')}
          className="h-11 sm:h-13 rounded-xl bg-slate-900 hover:bg-slate-800 active:scale-95 text-white font-bold text-xl border border-slate-800 transition-all flex items-center justify-center font-mono shadow-xs"
        >
          7
        </button>
        <button
          onClick={() => handleInput('8')}
          className="h-11 sm:h-13 rounded-xl bg-slate-900 hover:bg-slate-800 active:scale-95 text-white font-bold text-xl border border-slate-800 transition-all flex items-center justify-center font-mono shadow-xs"
        >
          8
        </button>
        <button
          onClick={() => handleInput('9')}
          className="h-11 sm:h-13 rounded-xl bg-slate-900 hover:bg-slate-800 active:scale-95 text-white font-bold text-xl border border-slate-800 transition-all flex items-center justify-center font-mono shadow-xs"
        >
          9
        </button>
        <button
          onClick={() => handleInput('×')}
          className="h-11 sm:h-13 rounded-xl bg-emerald-900/70 hover:bg-emerald-800 active:scale-95 text-emerald-200 font-bold text-xl border border-emerald-700/60 transition-all flex items-center justify-center font-mono shadow-xs"
        >
          ×
        </button>

        {/* Row 3 */}
        <button
          onClick={() => handleInput('4')}
          className="h-11 sm:h-13 rounded-xl bg-slate-900 hover:bg-slate-800 active:scale-95 text-white font-bold text-xl border border-slate-800 transition-all flex items-center justify-center font-mono shadow-xs"
        >
          4
        </button>
        <button
          onClick={() => handleInput('5')}
          className="h-11 sm:h-13 rounded-xl bg-slate-900 hover:bg-slate-800 active:scale-95 text-white font-bold text-xl border border-slate-800 transition-all flex items-center justify-center font-mono shadow-xs"
        >
          5
        </button>
        <button
          onClick={() => handleInput('6')}
          className="h-11 sm:h-13 rounded-xl bg-slate-900 hover:bg-slate-800 active:scale-95 text-white font-bold text-xl border border-slate-800 transition-all flex items-center justify-center font-mono shadow-xs"
        >
          6
        </button>
        <button
          onClick={() => handleInput('-')}
          className="h-11 sm:h-13 rounded-xl bg-emerald-900/70 hover:bg-emerald-800 active:scale-95 text-emerald-200 font-bold text-xl border border-emerald-700/60 transition-all flex items-center justify-center font-mono shadow-xs"
        >
          -
        </button>

        {/* Row 4 */}
        <button
          onClick={() => handleInput('1')}
          className="h-11 sm:h-13 rounded-xl bg-slate-900 hover:bg-slate-800 active:scale-95 text-white font-bold text-xl border border-slate-800 transition-all flex items-center justify-center font-mono shadow-xs"
        >
          1
        </button>
        <button
          onClick={() => handleInput('2')}
          className="h-11 sm:h-13 rounded-xl bg-slate-900 hover:bg-slate-800 active:scale-95 text-white font-bold text-xl border border-slate-800 transition-all flex items-center justify-center font-mono shadow-xs"
        >
          2
        </button>
        <button
          onClick={() => handleInput('3')}
          className="h-11 sm:h-13 rounded-xl bg-slate-900 hover:bg-slate-800 active:scale-95 text-white font-bold text-xl border border-slate-800 transition-all flex items-center justify-center font-mono shadow-xs"
        >
          3
        </button>
        <button
          onClick={() => handleInput('+')}
          className="h-11 sm:h-13 rounded-xl bg-emerald-900/70 hover:bg-emerald-800 active:scale-95 text-emerald-200 font-bold text-xl border border-emerald-700/60 transition-all flex items-center justify-center font-mono shadow-xs"
        >
          +
        </button>

        {/* Row 5 */}
        <button
          onClick={() => handleInput('00')}
          className="h-11 sm:h-13 rounded-xl bg-slate-900 hover:bg-slate-800 active:scale-95 text-white font-bold text-lg border border-slate-800 transition-all flex items-center justify-center font-mono"
        >
          00
        </button>
        <button
          onClick={() => handleInput('0')}
          className="h-11 sm:h-13 rounded-xl bg-slate-900 hover:bg-slate-800 active:scale-95 text-white font-bold text-xl border border-slate-800 transition-all flex items-center justify-center font-mono"
        >
          0
        </button>
        <button
          onClick={() => handleInput('.')}
          className="h-11 sm:h-13 rounded-xl bg-slate-900 hover:bg-slate-800 active:scale-95 text-white font-bold text-xl border border-slate-800 transition-all flex items-center justify-center font-mono"
        >
          .
        </button>
        <button
          onClick={handleCalculate}
          className="h-11 sm:h-13 rounded-xl bg-gradient-to-br from-amber-400 to-amber-500 hover:from-amber-300 hover:to-amber-400 active:scale-95 text-slate-950 font-black text-xl shadow-md shadow-amber-500/20 transition-all flex items-center justify-center font-mono"
        >
          =
        </button>
      </div>
    </div>
  );
};
