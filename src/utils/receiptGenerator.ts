import { jsPDF } from 'jspdf';
import { CashCounterEntry, BillingEntry, AppSettings } from '../types';
import { formatIndianCurrency, numberToWordsEnglish, numberToWordsHindi, formatDateTime } from './formatters';

export function generateCounterReceiptText(
  entry: CashCounterEntry,
  settings: AppSettings,
  language: 'en' | 'hi' = 'en'
): string {
  const isHi = language === 'hi';
  const header = `==============================\n   ${settings.receiptHeader.toUpperCase()}\n       BY ${settings.ownerName}\n==============================\n`;
  const sub = `Date: ${formatDateTime(entry.timestamp)}\n${entry.customerName ? `Customer: ${entry.customerName}\n` : ''}${entry.mobileNumber ? `Mobile: ${entry.mobileNumber}\n` : ''}------------------------------\nDENOMINATION BREAKDOWN:\n------------------------------\n`;

  // Sort denominations descending
  const sortedDenoms = Object.entries(entry.quantities)
    .filter(([_, q]) => q > 0)
    .sort(([a], [b]) => Number(b) - Number(a));

  let breakdown = '';
  sortedDenoms.forEach(([val, qty]) => {
    const amt = Number(val) * qty;
    breakdown += `₹${val.padEnd(5)} × ${qty.toString().padStart(4)} = ₹${amt.toLocaleString('en-IN')}\n`;
  });

  if (sortedDenoms.length === 0) {
    breakdown += `(No notes entered)\n`;
  }

  let totals = `------------------------------\nTOTAL NOTES : ${entry.totalNotes}\nNOTES TOTAL : ${formatIndianCurrency(entry.denominationTotal)}\n`;
  
  if (entry.otherPlus > 0) {
    totals += `OTHER (+)   : ${formatIndianCurrency(entry.otherPlus)}\n`;
  }
  if (entry.otherMinus > 0) {
    totals += `OTHER (-)   : ${formatIndianCurrency(entry.otherMinus)}\n`;
  }

  totals += `------------------------------\nFINAL CASH  : ${formatIndianCurrency(entry.finalTotal)}\n==============================\n`;

  const words = isHi 
    ? `शब्दों में: ${numberToWordsHindi(entry.finalTotal)}\n`
    : `In Words: ${numberToWordsEnglish(entry.finalTotal)}\n`;

  const footer = `\n${settings.receiptFooter}\nInstagram: @${settings.instagramHandle}\n==============================`;

  return header + sub + breakdown + totals + words + footer;
}

export function generateBillingReceiptText(
  bill: BillingEntry,
  settings: AppSettings
): string {
  let text = `==============================\n   ${settings.shopName.toUpperCase()}\n      INVOICE / CASH MEMO\n==============================\n`;
  text += `Bill No: ${bill.billNumber}\nDate: ${formatDateTime(bill.timestamp)}\nCustomer: ${bill.customerName}\nMobile: ${bill.mobileNumber}\n------------------------------\nITEMS:\n`;

  bill.items.forEach((item, idx) => {
    text += `${idx + 1}. ${item.name}\n   ${item.quantity} × ₹${item.rate} = ₹${item.total.toLocaleString('en-IN')}\n`;
  });

  text += `------------------------------\nSubtotal   : ${formatIndianCurrency(bill.subtotal)}\n`;
  if (bill.discountAmount > 0) {
    text += `Discount   : -${formatIndianCurrency(bill.discountAmount)}\n`;
  }
  if (bill.taxAmount > 0) {
    text += `Tax (${bill.taxPercent}%) : +${formatIndianCurrency(bill.taxAmount)}\n`;
  }
  text += `==============================\nGRAND TOTAL: ${formatIndianCurrency(bill.grandTotal)}\nPAID AMOUNT: ${formatIndianCurrency(bill.paidAmount)}\n`;
  
  if (bill.balanceAmount > 0) {
    text += `BALANCE DUE: ${formatIndianCurrency(bill.balanceAmount)}\n`;
  }

  text += `==============================\nIn Words: ${numberToWordsEnglish(bill.grandTotal)}\n\n${settings.receiptFooter}\nContact/Instagram: @${settings.instagramHandle}\n==============================`;
  return text;
}

// Generate PDF for Cash Counter
export function generateCounterPDF(
  entry: CashCounterEntry,
  settings: AppSettings,
  format: 'a4' | 'thermal' = 'thermal'
): void {
  try {
    if (format === 'thermal') {
      // 80mm roll receipt (width 80mm, height dynamic)
      const doc = new jsPDF({
        unit: 'mm',
        format: [80, 160]
      });

      doc.setFont('Helvetica', 'bold');
      doc.setFontSize(13);
      doc.text(settings.receiptHeader, 40, 10, { align: 'center' });
      
      doc.setFont('Helvetica', 'normal');
      doc.setFontSize(9);
      doc.text(`BY ${settings.ownerName}`, 40, 15, { align: 'center' });
      doc.text('CASH DENOMINATION RECEIPT', 40, 20, { align: 'center' });

      doc.setDrawColor(180, 180, 180);
      doc.setLineDashPattern([1, 1], 0);
      doc.line(5, 23, 75, 23);

      doc.setFontSize(8);
      doc.text(`Date: ${formatDateTime(entry.timestamp)}`, 5, 27);
      if (entry.customerName) {
        doc.text(`Party/Customer: ${entry.customerName}`, 5, 31);
      }
      if (entry.mobileNumber) {
        doc.text(`Mobile: ${entry.mobileNumber}`, 5, 35);
      }

      let y = entry.customerName ? 40 : 32;
      doc.line(5, y, 75, y);
      y += 4;

      doc.setFont('Helvetica', 'bold');
      doc.text('DENOM', 6, y);
      doc.text('QTY', 36, y, { align: 'center' });
      doc.text('AMOUNT (₹)', 74, y, { align: 'right' });
      y += 3;
      doc.line(5, y, 75, y);
      y += 4;

      doc.setFont('Helvetica', 'normal');
      const sortedDenoms = Object.entries(entry.quantities)
        .filter(([_, q]) => q > 0)
        .sort(([a], [b]) => Number(b) - Number(a));

      sortedDenoms.forEach(([val, qty]) => {
        const amt = Number(val) * qty;
        doc.text(`₹${val}`, 6, y);
        doc.text(`${qty}`, 36, y, { align: 'center' });
        doc.text(`${amt.toLocaleString('en-IN')}`, 74, y, { align: 'right' });
        y += 4.5;
      });

      if (sortedDenoms.length === 0) {
        doc.text('(No denominations entered)', 40, y, { align: 'center' });
        y += 5;
      }

      doc.line(5, y, 75, y);
      y += 4;

      doc.setFont('Helvetica', 'bold');
      doc.text('Total Notes:', 6, y);
      doc.text(`${entry.totalNotes}`, 74, y, { align: 'right' });
      y += 4;

      doc.text('Notes Amount:', 6, y);
      doc.text(`₹${entry.denominationTotal.toLocaleString('en-IN')}`, 74, y, { align: 'right' });
      y += 4;

      if (entry.otherPlus > 0) {
        doc.text('Other Plus (+):', 6, y);
        doc.text(`+ ₹${entry.otherPlus.toLocaleString('en-IN')}`, 74, y, { align: 'right' });
        y += 4;
      }
      if (entry.otherMinus > 0) {
        doc.text('Other Minus (-):', 6, y);
        doc.text(`- ₹${entry.otherMinus.toLocaleString('en-IN')}`, 74, y, { align: 'right' });
        y += 4;
      }

      doc.setLineDashPattern([], 0);
      doc.setLineWidth(0.4);
      doc.line(5, y, 75, y);
      y += 5;

      doc.setFontSize(11);
      doc.text('FINAL TOTAL:', 6, y);
      doc.text(`₹${entry.finalTotal.toLocaleString('en-IN')}`, 74, y, { align: 'right' });
      y += 5;

      doc.setLineWidth(0.1);
      doc.line(5, y, 75, y);
      y += 4;

      doc.setFont('Helvetica', 'italic');
      doc.setFontSize(7.5);
      const splitWords = doc.splitTextToSize(numberToWordsEnglish(entry.finalTotal), 68);
      doc.text(splitWords, 6, y);
      y += (splitWords.length * 3.5) + 3;

      doc.setFont('Helvetica', 'normal');
      doc.setFontSize(8);
      doc.text(settings.receiptFooter, 40, y, { align: 'center' });
      y += 4;
      if (settings.showInstagramOnReceipt) {
        doc.text(`Instagram: @${settings.instagramHandle}`, 40, y, { align: 'center' });
      }

      doc.save(`Cash_Receipt_${Date.now()}.pdf`);
    } else {
      // Standard A4
      const doc = new jsPDF({ unit: 'mm', format: 'a4' });
      doc.setFont('Helvetica', 'bold');
      doc.setFontSize(20);
      doc.setTextColor(6, 78, 59); // Deep emerald
      doc.text(settings.receiptHeader, 105, 20, { align: 'center' });
      
      doc.setFontSize(12);
      doc.setTextColor(50, 50, 50);
      doc.text(`BRAND: ${settings.ownerName} | CASH MANAGEMENT MEMO`, 105, 27, { align: 'center' });
      
      doc.setDrawColor(6, 78, 59);
      doc.setLineWidth(0.8);
      doc.line(20, 32, 190, 32);

      doc.setFontSize(10);
      doc.setFont('Helvetica', 'normal');
      doc.text(`Date & Time: ${formatDateTime(entry.timestamp)}`, 20, 40);
      doc.text(`Receipt ID: CS-${entry.id.substring(0, 8).toUpperCase()}`, 190, 40, { align: 'right' });

      if (entry.customerName) {
        doc.text(`Customer / Account: ${entry.customerName}`, 20, 46);
      }
      if (entry.mobileNumber) {
        doc.text(`Mobile: ${entry.mobileNumber}`, 190, 46, { align: 'right' });
      }

      let y = 54;
      doc.setFillColor(240, 245, 242);
      doc.rect(20, y, 170, 8, 'F');
      doc.setFont('Helvetica', 'bold');
      doc.text('DENOMINATION', 25, y + 5.5);
      doc.text('COUNT / QTY', 105, y + 5.5, { align: 'center' });
      doc.text('SUBTOTAL AMOUNT', 185, y + 5.5, { align: 'right' });
      y += 12;

      doc.setFont('Helvetica', 'normal');
      const sortedDenoms = Object.entries(entry.quantities)
        .filter(([_, q]) => q > 0)
        .sort(([a], [b]) => Number(b) - Number(a));

      sortedDenoms.forEach(([val, qty]) => {
        const amt = Number(val) * qty;
        doc.text(`₹ ${val}`, 25, y);
        doc.text(`${qty}`, 105, y, { align: 'center' });
        doc.text(`₹ ${amt.toLocaleString('en-IN')}`, 185, y, { align: 'right' });
        y += 7;
      });

      doc.line(20, y, 190, y);
      y += 8;

      doc.setFont('Helvetica', 'bold');
      doc.text('Total Notes Count:', 25, y);
      doc.text(`${entry.totalNotes} Notes`, 185, y, { align: 'right' });
      y += 7;

      doc.text('Denominations Total:', 25, y);
      doc.text(`₹ ${entry.denominationTotal.toLocaleString('en-IN')}`, 185, y, { align: 'right' });
      y += 7;

      if (entry.otherPlus > 0) {
        doc.text('Other Plus (+):', 25, y);
        doc.text(`+ ₹ ${entry.otherPlus.toLocaleString('en-IN')}`, 185, y, { align: 'right' });
        y += 7;
      }
      if (entry.otherMinus > 0) {
        doc.text('Other Minus (-):', 25, y);
        doc.text(`- ₹ ${entry.otherMinus.toLocaleString('en-IN')}`, 185, y, { align: 'right' });
        y += 7;
      }

      y += 2;
      doc.setFillColor(254, 240, 138); // Yellow highlight
      doc.rect(20, y, 170, 10, 'F');
      doc.setFontSize(13);
      doc.setTextColor(20, 20, 20);
      doc.text('GRAND CASH TOTAL:', 25, y + 7);
      doc.text(`₹ ${entry.finalTotal.toLocaleString('en-IN')}`, 185, y + 7, { align: 'right' });
      y += 16;

      doc.setFontSize(10);
      doc.setFont('Helvetica', 'italic');
      doc.text(`Amount in Words: ${numberToWordsEnglish(entry.finalTotal)}`, 20, y);
      y += 6;
      doc.text(`Hindi: ${numberToWordsHindi(entry.finalTotal)}`, 20, y);

      y += 20;
      doc.setFont('Helvetica', 'normal');
      doc.text('Authorized Signature / Stamp', 190, y, { align: 'right' });

      y += 15;
      doc.setFontSize(9);
      doc.setTextColor(100, 100, 100);
      doc.text(settings.receiptFooter, 105, y, { align: 'center' });
      if (settings.showInstagramOnReceipt) {
        doc.text(`Instagram: @${settings.instagramHandle}`, 105, y + 5, { align: 'center' });
      }

      doc.save(`Cash_Report_A4_${Date.now()}.pdf`);
    }
  } catch (err) {
    console.error('PDF Generation Error:', err);
    alert('Could not generate PDF directly. Please use the Print option.');
  }
}
