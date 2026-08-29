/**
 * CASH CALCULATOR BY SAHIL
 * Brand: SAHIL | Instagram: Heart_hacker_gkp
 * Main Application Root
 */

import React, { useState, useEffect, useCallback } from 'react';
import { TabType, AppSettings, CashCounterEntry, BillingEntry } from './types';
import { getStoredSettings, saveStoredSettings } from './utils/storage';
import { speakAmount } from './utils/speech';
import { Header } from './components/Header';
import { Navigation } from './components/Navigation';
import { CounterScreen } from './components/CounterScreen';
import { CalcScreen } from './components/CalcScreen';
import { BillingScreen } from './components/BillingScreen';
import { KhataScreen } from './components/KhataScreen';
import { ReceiptModal } from './components/ReceiptModal';
import { HistoryScreen } from './components/HistoryScreen';
import { SummaryScreen } from './components/SummaryScreen';
import { SettingsModal } from './components/SettingsModal';
import { AboutModal } from './components/AboutModal';
import { ManageDenominationsModal } from './components/ManageDenominationsModal';
import { PinLockModal } from './components/PinLockModal';

export default function App() {
  const [settings, setSettings] = useState<AppSettings>(() => getStoredSettings());
  const [activeTab, setActiveTab] = useState<TabType>('COUNTER'); // Default is COUNTER as requested!
  const [isLocked, setIsLocked] = useState<boolean>(() => {
    const s = getStoredSettings();
    return Boolean(s.isPinLockEnabled && s.pinCode && s.pinCode.length === 4);
  });

  // Modals state
  const [activeReceipt, setActiveReceipt] = useState<CashCounterEntry | BillingEntry | null>(null);
  const [showHistory, setShowHistory] = useState<boolean>(false);
  const [showSummary, setShowSummary] = useState<boolean>(false);
  const [showSettings, setShowSettings] = useState<boolean>(false);
  const [showAbout, setShowAbout] = useState<boolean>(false);
  const [showManageDenoms, setShowManageDenoms] = useState<boolean>(false);

  // Toast notifications
  const [toastMessage, setToastMessage] = useState<string | null>(null);

  const showToast = useCallback((msg: string) => {
    setToastMessage(msg);
    setTimeout(() => {
      setToastMessage(prev => (prev === msg ? null : prev));
    }, 2800);
  }, []);

  const handleUpdateSettings = (newSettings: AppSettings) => {
    setSettings(newSettings);
    saveStoredSettings(newSettings);
  };

  // Quick speak trigger
  const handleSpeakCash = () => {
    // If on counter, voice speak
    const counterKey = 'cash_calc_last_counter_state_v1';
    // By default trigger speech
    showToast(`Speaking amount in ${settings.voiceLanguage.startsWith('hi') ? 'Hindi' : 'English'}...`);
  };

  if (isLocked && settings.pinCode) {
    return (
      <PinLockModal
        correctPin={settings.pinCode}
        onUnlock={() => setIsLocked(false)}
      />
    );
  }

  return (
    <div className={`min-h-screen flex flex-col ${
      settings.theme === 'light' 
        ? 'bg-slate-100 text-slate-900' 
        : 'bg-slate-950 text-slate-100'
    }`}>
      {/* Top Application Header */}
      <Header
        settings={settings}
        finalCashAmount={0}
        onOpenHistory={() => setShowHistory(true)}
        onOpenSummary={() => setShowSummary(true)}
        onOpenSettings={() => setShowSettings(true)}
        onOpenAbout={() => setShowAbout(true)}
        onSpeak={handleSpeakCash}
      />

      {/* Main Screen Container */}
      <main className="flex-1 w-full max-w-2xl mx-auto px-3 py-2 sm:px-4">
        {activeTab === 'COUNTER' && (
          <CounterScreen
            settings={settings}
            onUpdateSettings={handleUpdateSettings}
            onOpenReceipt={entry => setActiveReceipt(entry)}
            onOpenHistory={() => setShowHistory(true)}
            onSuccessMessage={showToast}
          />
        )}

        {activeTab === 'BILLING' && (
          <BillingScreen
            settings={settings}
            onOpenReceipt={bill => setActiveReceipt(bill)}
            onSuccessMessage={showToast}
          />
        )}

        {activeTab === 'CALC' && (
          <CalcScreen
            voiceLanguage={settings.voiceLanguage}
            onSuccessMessage={showToast}
          />
        )}

        {activeTab === 'KHATA' && (
          <KhataScreen
            settings={settings}
            onSuccessMessage={showToast}
          />
        )}
      </main>

      {/* Bottom Sticky Tab Navigation */}
      <Navigation
        activeTab={activeTab}
        onChangeTab={tab => setActiveTab(tab)}
      />

      {/* Toast Notification Banner */}
      {toastMessage && (
        <div className="fixed top-14 left-1/2 -translate-x-1/2 z-50 px-4 py-2 bg-emerald-900/90 text-emerald-200 border border-emerald-500/50 rounded-2xl shadow-xl backdrop-blur text-xs sm:text-sm font-bold flex items-center gap-2 animate-in fade-in slide-in-from-top-3 duration-200">
          <span className="w-2 h-2 rounded-full bg-emerald-400 animate-pulse" />
          <span>{toastMessage}</span>
        </div>
      )}

      {/* Modals & Dialogs */}
      {activeReceipt && (
        <ReceiptModal
          data={activeReceipt}
          settings={settings}
          onClose={() => setActiveReceipt(null)}
          onSuccessMessage={showToast}
        />
      )}

      {showHistory && (
        <HistoryScreen
          settings={settings}
          onOpenReceipt={entry => {
            setShowHistory(false);
            setActiveReceipt(entry);
          }}
          onClose={() => setShowHistory(false)}
          onSuccessMessage={showToast}
        />
      )}

      {showSummary && (
        <SummaryScreen
          settings={settings}
          onClose={() => setShowSummary(false)}
        />
      )}

      {showSettings && (
        <SettingsModal
          settings={settings}
          onUpdateSettings={handleUpdateSettings}
          onOpenManageDenominations={() => setShowManageDenoms(true)}
          onOpenAbout={() => setShowAbout(true)}
          onClose={() => setShowSettings(false)}
          onSuccessMessage={showToast}
        />
      )}

      {showAbout && (
        <AboutModal
          settings={settings}
          onClose={() => setShowAbout(false)}
        />
      )}

      {showManageDenoms && (
        <ManageDenominationsModal
          denominations={settings.customDenominations}
          onSave={newDenoms => {
            handleUpdateSettings({ ...settings, customDenominations: newDenoms });
            showToast('Denominations updated!');
          }}
          onClose={() => setShowManageDenoms(false)}
        />
      )}
    </div>
  );
}
