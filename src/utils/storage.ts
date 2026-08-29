import { 
  AppSettings, 
  CashCounterEntry, 
  BillingEntry, 
  KhataCustomer, 
  KhataTransaction, 
  Denomination 
} from '../types';

const STORAGE_KEYS = {
  SETTINGS: 'cash_calc_settings_v1',
  COUNTER_HISTORY: 'cash_calc_counter_history_v1',
  BILLING_HISTORY: 'cash_calc_billing_history_v1',
  KHATA_CUSTOMERS: 'cash_calc_khata_customers_v1',
  KHATA_TRANSACTIONS: 'cash_calc_khata_transactions_v1',
  LAST_COUNTER_STATE: 'cash_calc_last_counter_state_v1',
  CALC_HISTORY: 'cash_calc_math_history_v1'
};

export const DEFAULT_DENOMINATIONS: Denomination[] = [
  { id: '500', value: 500, label: '₹500', enabled: true, color: 'border-amber-600/40 bg-amber-950/20 text-amber-300' },
  { id: '200', value: 200, label: '₹200', enabled: true, color: 'border-orange-600/40 bg-orange-950/20 text-orange-300' },
  { id: '100', value: 100, label: '₹100', enabled: true, color: 'border-purple-600/40 bg-purple-950/20 text-purple-300' },
  { id: '50', value: 50, label: '₹50', enabled: true, color: 'border-cyan-600/40 bg-cyan-950/20 text-cyan-300' },
  { id: '20', value: 20, label: '₹20', enabled: true, color: 'border-yellow-600/40 bg-yellow-950/20 text-yellow-300' },
  { id: '10', value: 10, label: '₹10', enabled: true, color: 'border-amber-700/40 bg-amber-950/20 text-amber-400' },
  { id: '5', value: 5, label: '₹5', enabled: true, color: 'border-emerald-600/40 bg-emerald-950/20 text-emerald-300' },
  { id: '2', value: 2, label: '₹2', enabled: true, color: 'border-slate-600/40 bg-slate-800/40 text-slate-300' },
  { id: '1', value: 1, label: '₹1', enabled: true, color: 'border-slate-600/40 bg-slate-800/40 text-slate-300' }
];

export const DEFAULT_SETTINGS: AppSettings = {
  shopName: 'SAHIL CASH STORE',
  ownerName: 'SAHIL',
  instagramHandle: 'Heart_hacker_gkp',
  currencySymbol: '₹',
  language: 'en',
  voiceLanguage: 'hi-IN',
  theme: 'emerald',
  isPinLockEnabled: false,
  pinCode: '',
  receiptHeader: 'CASH CALCULATOR BY SAHIL',
  receiptFooter: 'Thank you for your business! Visit Again.',
  showInstagramOnReceipt: true,
  autoSpeakOnCalculate: false,
  customDenominations: DEFAULT_DENOMINATIONS
};

// Seed sample customer for demonstration if storage is empty
const INITIAL_CUSTOMERS: KhataCustomer[] = [
  {
    id: 'cust_1',
    name: 'Rajesh Kumar Verma',
    mobile: '9876543210',
    accountNumber: 'ACC-101',
    address: 'Gorakhpur, UP',
    createdAt: Date.now() - 86400000 * 5,
    totalJama: 12000,
    totalUdhar: 17500,
    balance: 5500 // owes 5500
  },
  {
    id: 'cust_2',
    name: 'Pooja Sharma',
    mobile: '9812345678',
    accountNumber: 'ACC-102',
    address: 'Civil Lines, Gorakhpur',
    createdAt: Date.now() - 86400000 * 3,
    totalJama: 8500,
    totalUdhar: 8500,
    balance: 0 // settled
  }
];

const INITIAL_TRANSACTIONS: KhataTransaction[] = [
  {
    id: 'tx_1',
    customerId: 'cust_1',
    type: 'UDHAR',
    amount: 17500,
    timestamp: Date.now() - 86400000 * 4,
    paymentMode: 'CASH',
    remark: 'Goods purchased on credit (Bill #1042)'
  },
  {
    id: 'tx_2',
    customerId: 'cust_1',
    type: 'JAMA',
    amount: 12000,
    timestamp: Date.now() - 86400000 * 2,
    paymentMode: 'UPI',
    remark: 'Part payment via PhonePe'
  }
];

// Helper to safely read from localStorage
export function getStoredSettings(): AppSettings {
  try {
    const raw = localStorage.getItem(STORAGE_KEYS.SETTINGS);
    if (!raw) return DEFAULT_SETTINGS;
    return { ...DEFAULT_SETTINGS, ...JSON.parse(raw) };
  } catch {
    return DEFAULT_SETTINGS;
  }
}

export function saveStoredSettings(settings: AppSettings): void {
  try {
    localStorage.setItem(STORAGE_KEYS.SETTINGS, JSON.stringify(settings));
  } catch (e) {
    console.error('Error saving settings:', e);
  }
}

export function getCounterHistory(): CashCounterEntry[] {
  try {
    const raw = localStorage.getItem(STORAGE_KEYS.COUNTER_HISTORY);
    return raw ? JSON.parse(raw) : [];
  } catch {
    return [];
  }
}

export function saveCounterEntry(entry: CashCounterEntry): void {
  try {
    const history = getCounterHistory();
    const updated = [entry, ...history];
    localStorage.setItem(STORAGE_KEYS.COUNTER_HISTORY, JSON.stringify(updated));
  } catch (e) {
    console.error('Error saving counter entry:', e);
  }
}

export function deleteCounterEntry(id: string): void {
  try {
    const history = getCounterHistory().filter(e => e.id !== id);
    localStorage.setItem(STORAGE_KEYS.COUNTER_HISTORY, JSON.stringify(history));
  } catch (e) {
    console.error('Error deleting counter entry:', e);
  }
}

export function getBillingHistory(): BillingEntry[] {
  try {
    const raw = localStorage.getItem(STORAGE_KEYS.BILLING_HISTORY);
    return raw ? JSON.parse(raw) : [];
  } catch {
    return [];
  }
}

export function saveBillingEntry(entry: BillingEntry): void {
  try {
    const history = getBillingHistory();
    const updated = [entry, ...history];
    localStorage.setItem(STORAGE_KEYS.BILLING_HISTORY, JSON.stringify(updated));
  } catch (e) {
    console.error('Error saving bill:', e);
  }
}

export function deleteBillingEntry(id: string): void {
  try {
    const history = getBillingHistory().filter(e => e.id !== id);
    localStorage.setItem(STORAGE_KEYS.BILLING_HISTORY, JSON.stringify(history));
  } catch (e) {
    console.error('Error deleting bill:', e);
  }
}

export function getKhataCustomers(): KhataCustomer[] {
  try {
    const raw = localStorage.getItem(STORAGE_KEYS.KHATA_CUSTOMERS);
    if (!raw) {
      localStorage.setItem(STORAGE_KEYS.KHATA_CUSTOMERS, JSON.stringify(INITIAL_CUSTOMERS));
      return INITIAL_CUSTOMERS;
    }
    return JSON.parse(raw);
  } catch {
    return INITIAL_CUSTOMERS;
  }
}

export function saveKhataCustomers(customers: KhataCustomer[]): void {
  try {
    localStorage.setItem(STORAGE_KEYS.KHATA_CUSTOMERS, JSON.stringify(customers));
  } catch (e) {
    console.error('Error saving khata customers:', e);
  }
}

export function getKhataTransactions(): KhataTransaction[] {
  try {
    const raw = localStorage.getItem(STORAGE_KEYS.KHATA_TRANSACTIONS);
    if (!raw) {
      localStorage.setItem(STORAGE_KEYS.KHATA_TRANSACTIONS, JSON.stringify(INITIAL_TRANSACTIONS));
      return INITIAL_TRANSACTIONS;
    }
    return JSON.parse(raw);
  } catch {
    return INITIAL_TRANSACTIONS;
  }
}

export function saveKhataTransactions(transactions: KhataTransaction[]): void {
  try {
    localStorage.setItem(STORAGE_KEYS.KHATA_TRANSACTIONS, JSON.stringify(transactions));
  } catch (e) {
    console.error('Error saving khata transactions:', e);
  }
}

export function getCalcHistory(): string[] {
  try {
    const raw = localStorage.getItem(STORAGE_KEYS.CALC_HISTORY);
    return raw ? JSON.parse(raw) : [];
  } catch {
    return [];
  }
}

export function saveCalcHistory(history: string[]): void {
  try {
    localStorage.setItem(STORAGE_KEYS.CALC_HISTORY, JSON.stringify(history.slice(0, 50)));
  } catch (e) {
    console.error('Error saving calc history:', e);
  }
}

// Backup all app data to JSON string
export function exportAllDataJSON(): string {
  const data = {
    appName: 'CASH CALCULATOR BY SAHIL',
    version: '1.0.0',
    exportDate: new Date().toISOString(),
    instagram: 'Heart_hacker_gkp',
    settings: getStoredSettings(),
    counterHistory: getCounterHistory(),
    billingHistory: getBillingHistory(),
    khataCustomers: getKhataCustomers(),
    khataTransactions: getKhataTransactions(),
    calcHistory: getCalcHistory()
  };
  return JSON.stringify(data, null, 2);
}

// Restore data from parsed JSON
export function importAllDataJSON(jsonStr: string): { success: boolean; message: string } {
  try {
    const parsed = JSON.parse(jsonStr);
    if (parsed.settings) localStorage.setItem(STORAGE_KEYS.SETTINGS, JSON.stringify(parsed.settings));
    if (parsed.counterHistory) localStorage.setItem(STORAGE_KEYS.COUNTER_HISTORY, JSON.stringify(parsed.counterHistory));
    if (parsed.billingHistory) localStorage.setItem(STORAGE_KEYS.BILLING_HISTORY, JSON.stringify(parsed.billingHistory));
    if (parsed.khataCustomers) localStorage.setItem(STORAGE_KEYS.KHATA_CUSTOMERS, JSON.stringify(parsed.khataCustomers));
    if (parsed.khataTransactions) localStorage.setItem(STORAGE_KEYS.KHATA_TRANSACTIONS, JSON.stringify(parsed.khataTransactions));
    if (parsed.calcHistory) localStorage.setItem(STORAGE_KEYS.CALC_HISTORY, JSON.stringify(parsed.calcHistory));
    return { success: true, message: 'Data restored successfully!' };
  } catch (err: any) {
    return { success: false, message: `Failed to restore data: ${err.message || 'Invalid format'}` };
  }
}

// Clear all local records safely
export function clearAllLocalData(): void {
  Object.values(STORAGE_KEYS).forEach(k => localStorage.removeItem(k));
}
