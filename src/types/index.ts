export type TabType = 'COUNTER' | 'BILLING' | 'CALC' | 'KHATA';

export interface Denomination {
  id: string;
  value: number;
  label: string;
  isCustom?: boolean;
  enabled: boolean;
  color?: string;
}

export interface CounterState {
  quantities: Record<string, number>;
  otherPlus: number;
  otherMinus: number;
  customerName?: string;
  mobileNumber?: string;
  remark?: string;
}

export interface CashCounterEntry {
  id: string;
  timestamp: number;
  type: 'COUNTER';
  customerName?: string;
  mobileNumber?: string;
  quantities: Record<string, number>;
  denominationTotal: number;
  otherPlus: number;
  otherMinus: number;
  finalTotal: number;
  totalNotes: number;
  remark?: string;
}

export interface BillItem {
  id: string;
  name: string;
  quantity: number;
  rate: number;
  discountPercent: number;
  total: number;
}

export interface BillingEntry {
  id: string;
  billNumber: string;
  timestamp: number;
  type: 'BILLING';
  customerName: string;
  mobileNumber: string;
  items: BillItem[];
  subtotal: number;
  discountAmount: number;
  taxPercent: number;
  taxAmount: number;
  grandTotal: number;
  paidAmount: number;
  balanceAmount: number;
  remark?: string;
}

export type KhataTransactionType = 'JAMA' | 'UDHAR';

export interface KhataTransaction {
  id: string;
  customerId: string;
  type: KhataTransactionType;
  amount: number;
  timestamp: number;
  paymentMode: 'CASH' | 'UPI' | 'BANK' | 'OTHER';
  remark?: string;
  billId?: string;
}

export interface KhataCustomer {
  id: string;
  name: string;
  mobile: string;
  accountNumber?: string;
  address?: string;
  createdAt: number;
  totalJama: number; // Credit given by customer
  totalUdhar: number; // Debit / Credit taken by customer
  balance: number; // Positive = customer will give you (Udhar due), Negative = you owe customer
}

export interface AppSettings {
  shopName: string;
  ownerName: string;
  instagramHandle: string;
  currencySymbol: string;
  language: 'en' | 'hi';
  voiceLanguage: 'hi-IN' | 'en-IN' | 'en-US';
  theme: 'dark' | 'emerald' | 'light';
  isPinLockEnabled: boolean;
  pinCode: string;
  receiptHeader: string;
  receiptFooter: string;
  showInstagramOnReceipt: boolean;
  autoSpeakOnCalculate: boolean;
  customDenominations: Denomination[];
}

export type HistoryEntry = CashCounterEntry | BillingEntry;
