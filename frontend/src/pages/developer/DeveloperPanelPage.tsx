import React, { useState, useEffect } from 'react';
import { developerApi, AuditLogSearchParams } from '../../api/developer';
import {
  AuditLogItemDto,
  SystemHealthDto,
  SystemErrorLogItemDto,
  SupportCardDto,
  SystemSettingsDto,
} from '../../types';
import {
  Terminal,
  Activity,
  ScrollText,
  AlertOctagon,
  LifeBuoy,
  Settings,
  Database,
  Cpu,
  RefreshCw,
  Search,
  Filter,
  CheckCircle2,
  XCircle,
  Eye,
  Save,
  Phone,
  Send,
  Sparkles,
  ChevronLeft,
  ChevronRight,
  Server,
  Layers,
} from 'lucide-react';

export const DeveloperPanelPage: React.FC = () => {
  const [activeTab, setActiveTab] = useState<'AUDIT' | 'HEALTH' | 'ERRORS' | 'SUPPORT_CARD' | 'SETTINGS'>('HEALTH');

  // Tab 1: Audit Logs State
  const [auditLogs, setAuditLogs] = useState<AuditLogItemDto[]>([]);
  const [auditTotal, setAuditTotal] = useState(0);
  const [auditPage, setAuditPage] = useState(0);
  const [auditTotalPages, setAuditTotalPages] = useState(1);
  const [auditLoading, setAuditLoading] = useState(false);
  const [filterUser, setFilterUser] = useState('');
  const [filterAction, setFilterAction] = useState('ALL');
  const [filterEntity, setFilterEntity] = useState('ALL');
  const [selectedAuditLog, setSelectedAuditLog] = useState<AuditLogItemDto | null>(null);

  // Tab 2: System Health State
  const [health, setHealth] = useState<SystemHealthDto | null>(null);
  const [healthLoading, setHealthLoading] = useState(false);

  // Tab 3: Recent Errors State
  const [errors, setErrors] = useState<SystemErrorLogItemDto[]>([]);
  const [errorsLoading, setErrorsLoading] = useState(false);
  const [expandedErrorId, setExpandedErrorId] = useState<number | null>(null);

  // Tab 4: Support Card State
  const [supportCard, setSupportCard] = useState<SupportCardDto>({
    supportName: '',
    supportPhone: '',
    supportTelegram: '',
  });
  const [supportSaving, setSupportSaving] = useState(false);
  const [supportSuccess, setSupportSuccess] = useState(false);

  // Tab 5: System Settings State
  const [systemSettings, setSystemSettings] = useState<SystemSettingsDto>({
    passMark: 5.0,
    receiptPrefix: 'REC-',
    defaultExchangeRate: 4100,
  });
  const [settingsSaving, setSettingsSaving] = useState(false);
  const [settingsSuccess, setSettingsSuccess] = useState(false);

  // Fetch Health
  const loadHealth = async () => {
    setHealthLoading(true);
    try {
      const data = await developerApi.getSystemHealth();
      setHealth(data);
    } catch (err) {
      console.error('Failed to load system health:', err);
    } finally {
      setHealthLoading(false);
    }
  };

  // Fetch Audit Logs
  const loadAuditLogs = async (page = 0) => {
    setAuditLoading(true);
    try {
      const params: AuditLogSearchParams = {
        username: filterUser.trim() || undefined,
        actionType: filterAction !== 'ALL' ? filterAction : undefined,
        entityName: filterEntity !== 'ALL' ? filterEntity : undefined,
        page,
        size: 10,
      };
      const res = await developerApi.searchAuditLogs(params);
      setAuditLogs(res.content);
      setAuditTotal(res.totalElements);
      setAuditPage(res.pageNumber);
      setAuditTotalPages(res.totalPages);
    } catch (err) {
      console.error('Failed to load audit logs:', err);
    } finally {
      setAuditLoading(false);
    }
  };

  // Fetch Errors
  const loadErrors = async () => {
    setErrorsLoading(true);
    try {
      const data = await developerApi.getRecentErrors(30);
      setErrors(data);
    } catch (err) {
      console.error('Failed to load errors:', err);
    } finally {
      setErrorsLoading(false);
    }
  };

  // Fetch Support Card
  const loadSupportCard = async () => {
    try {
      const data = await developerApi.getSupportCard();
      setSupportCard(data);
    } catch (err) {
      console.error('Failed to load support card:', err);
    }
  };

  // Fetch System Settings
  const loadSystemSettings = async () => {
    try {
      const data = await developerApi.getSystemSettings();
      setSystemSettings(data);
    } catch (err) {
      console.error('Failed to load system settings:', err);
    }
  };

  // Initial load based on tab
  useEffect(() => {
    if (activeTab === 'HEALTH') loadHealth();
    else if (activeTab === 'AUDIT') loadAuditLogs(0);
    else if (activeTab === 'ERRORS') loadErrors();
    else if (activeTab === 'SUPPORT_CARD') loadSupportCard();
    else if (activeTab === 'SETTINGS') loadSystemSettings();
  }, [activeTab]);

  // Save Support Card
  const handleSaveSupportCard = async (e: React.FormEvent) => {
    e.preventDefault();
    setSupportSaving(true);
    setSupportSuccess(false);
    try {
      await developerApi.updateSupportCard(supportCard);
      setSupportSuccess(true);
      setTimeout(() => setSupportSuccess(false), 3000);
    } catch (err) {
      console.error('Failed to update support card:', err);
      alert('មិនអាចរក្សាទុកព័ត៌មានជំនួយបានទេ');
    } finally {
      setSupportSaving(false);
    }
  };

  // Save System Settings
  const handleSaveSettings = async (e: React.FormEvent) => {
    e.preventDefault();
    setSettingsSaving(true);
    setSettingsSuccess(false);
    try {
      await developerApi.updateSystemSettings(systemSettings);
      setSettingsSuccess(true);
      setTimeout(() => setSettingsSuccess(false), 3000);
    } catch (err) {
      console.error('Failed to update settings:', err);
      alert('មិនអាចរក្សាទុកការកំណត់ប្រព័ន្ធបានទេ');
    } finally {
      setSettingsSaving(false);
    }
  };

  return (
    <div className="space-y-6">
      {/* Top Header */}
      <div className="bg-slate-900 rounded-2xl p-6 text-white shadow-lg flex flex-col md:flex-row md:items-center md:justify-between gap-4 border border-slate-800">
        <div>
          <div className="flex items-center space-x-2.5">
            <div className="p-2 bg-indigo-600/30 border border-indigo-500/40 rounded-xl text-indigo-400">
              <Terminal className="w-6 h-6" />
            </div>
            <div>
              <h1 className="text-2xl font-bold tracking-tight">ផ្ទាំងគ្រប់គ្រងអ្នកអភិវឌ្ឍន៍ (Developer Panel)</h1>
              <p className="text-slate-400 text-xs mt-0.5">
                ការត្រួតពិនិត្យសុខភាពប្រព័ន្ធ សវនកម្មកត់ត្រា កំហុស និងការកំណត់ស្នូល
              </p>
            </div>
          </div>
        </div>

        <div className="flex items-center space-x-2">
          <span className="px-3 py-1 rounded-full text-xs font-semibold bg-emerald-500/20 text-emerald-400 border border-emerald-500/30 flex items-center space-x-1.5">
            <span className="w-2 h-2 rounded-full bg-emerald-400 animate-pulse"></span>
            <span>DEVELOPER ONLY</span>
          </span>
        </div>
      </div>

      {/* Navigation Tabs */}
      <div className="flex items-center space-x-1 bg-white p-1.5 rounded-2xl border border-slate-200 text-xs font-semibold overflow-x-auto shadow-sm">
        <button
          onClick={() => setActiveTab('HEALTH')}
          className={`flex items-center space-x-2 px-4 py-2.5 rounded-xl transition-all whitespace-nowrap ${
            activeTab === 'HEALTH'
              ? 'bg-indigo-600 text-white shadow-sm'
              : 'text-slate-600 hover:text-slate-900 hover:bg-slate-50'
          }`}
        >
          <Activity className="w-4 h-4" />
          <span>សុខភាពប្រព័ន្ធ (System Health)</span>
        </button>

        <button
          onClick={() => setActiveTab('AUDIT')}
          className={`flex items-center space-x-2 px-4 py-2.5 rounded-xl transition-all whitespace-nowrap ${
            activeTab === 'AUDIT'
              ? 'bg-indigo-600 text-white shadow-sm'
              : 'text-slate-600 hover:text-slate-900 hover:bg-slate-50'
          }`}
        >
          <ScrollText className="w-4 h-4" />
          <span>កំណត់ហេតុសវនកម្ម (Audit Logs)</span>
        </button>

        <button
          onClick={() => setActiveTab('ERRORS')}
          className={`flex items-center space-x-2 px-4 py-2.5 rounded-xl transition-all whitespace-nowrap ${
            activeTab === 'ERRORS'
              ? 'bg-indigo-600 text-white shadow-sm'
              : 'text-slate-600 hover:text-slate-900 hover:bg-slate-50'
          }`}
        >
          <AlertOctagon className="w-4 h-4" />
          <span>កំហុសប្រព័ន្ធ (Recent Errors)</span>
        </button>

        <button
          onClick={() => setActiveTab('SUPPORT_CARD')}
          className={`flex items-center space-x-2 px-4 py-2.5 rounded-xl transition-all whitespace-nowrap ${
            activeTab === 'SUPPORT_CARD'
              ? 'bg-indigo-600 text-white shadow-sm'
              : 'text-slate-600 hover:text-slate-900 hover:bg-slate-50'
          }`}
        >
          <LifeBuoy className="w-4 h-4" />
          <span>ប័ណ្ណជំនួយបច្ចេកវិទ្យា (Support Card)</span>
        </button>

        <button
          onClick={() => setActiveTab('SETTINGS')}
          className={`flex items-center space-x-2 px-4 py-2.5 rounded-xl transition-all whitespace-nowrap ${
            activeTab === 'SETTINGS'
              ? 'bg-indigo-600 text-white shadow-sm'
              : 'text-slate-600 hover:text-slate-900 hover:bg-slate-50'
          }`}
        >
          <Settings className="w-4 h-4" />
          <span>ការកំណត់ប្រព័ន្ធ (System Settings)</span>
        </button>
      </div>

      {/* ======================================================== */}
      {/* TAB 1: SYSTEM HEALTH                                     */}
      {/* ======================================================== */}
      {activeTab === 'HEALTH' && (
        <div className="space-y-6">
          <div className="flex items-center justify-between">
            <h2 className="text-base font-bold text-slate-800">ស្ថានភាព និងសូចនាករសុខភាពប្រព័ន្ធ</h2>
            <button
              onClick={loadHealth}
              disabled={healthLoading}
              className="flex items-center space-x-1.5 px-3 py-1.5 bg-white border border-slate-200 rounded-xl text-xs font-semibold text-slate-700 hover:bg-slate-50 shadow-sm"
            >
              <RefreshCw className={`w-3.5 h-3.5 ${healthLoading ? 'animate-spin text-indigo-600' : ''}`} />
              <span>ពិនិត្យឡើងវិញ (Refresh)</span>
            </button>
          </div>

          {healthLoading && !health ? (
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4 animate-pulse">
              {[1, 2, 3].map((i) => (
                <div key={i} className="h-40 bg-slate-200 rounded-2xl"></div>
              ))}
            </div>
          ) : health ? (
            <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
              {/* Card 1: Oracle 23ai Database */}
              <div className="bg-white rounded-2xl p-6 border border-slate-100 shadow-sm flex flex-col justify-between">
                <div>
                  <div className="flex items-center justify-between mb-4">
                    <div className="flex items-center space-x-2.5">
                      <div className="p-2 rounded-xl bg-rose-50 text-rose-600">
                        <Database className="w-5 h-5" />
                      </div>
                      <div>
                        <h3 className="font-bold text-slate-800 text-sm">Oracle AI Database 23ai</h3>
                        <p className="text-[11px] text-slate-400">Database Connection</p>
                      </div>
                    </div>
                    <span
                      className={`px-2.5 py-1 rounded-full text-[11px] font-bold flex items-center space-x-1 ${
                        health.dbStatus === 'CONNECTED'
                          ? 'bg-emerald-100 text-emerald-800 border border-emerald-200'
                          : 'bg-rose-100 text-rose-800 border border-rose-200'
                      }`}
                    >
                      {health.dbStatus === 'CONNECTED' ? (
                        <>
                          <CheckCircle2 className="w-3.5 h-3.5" />
                          <span>ដំណើរការល្អ (CONNECTED)</span>
                        </>
                      ) : (
                        <>
                          <XCircle className="w-3.5 h-3.5" />
                          <span>ដាច់ការតភ្ជាប់</span>
                        </>
                      )}
                    </span>
                  </div>

                  <div className="space-y-2 text-xs">
                    <div className="flex justify-between py-1 border-b border-slate-100">
                      <span className="text-slate-400">កម្រិតពន្យារពេល (Latency)៖</span>
                      <span className="font-bold text-slate-700">{health.dbLatencyMs} ms</span>
                    </div>
                    <div className="flex justify-between py-1 border-b border-slate-100">
                      <span className="text-slate-400">ការតភ្ជាប់សកម្ម (Active Pool)៖</span>
                      <span className="font-bold text-slate-700">{health.activeDbConnections ?? '0/10'}</span>
                    </div>
                    <div className="py-1">
                      <span className="text-slate-400 block text-[11px] mb-0.5">កំណែទិន្នន័យ (Version)៖</span>
                      <span className="text-slate-600 text-[11px] font-mono line-clamp-2">{health.dbVersion}</span>
                    </div>
                  </div>
                </div>
              </div>

              {/* Card 2: Application Version & Uptime */}
              <div className="bg-white rounded-2xl p-6 border border-slate-100 shadow-sm flex flex-col justify-between">
                <div>
                  <div className="flex items-center space-x-2.5 mb-4">
                    <div className="p-2 rounded-xl bg-indigo-50 text-indigo-600">
                      <Server className="w-5 h-5" />
                    </div>
                    <div>
                      <h3 className="font-bold text-slate-800 text-sm">School Management Server</h3>
                      <p className="text-[11px] text-slate-400">Spring Boot 3.3.5 / Java 21</p>
                    </div>
                  </div>

                  <div className="space-y-2 text-xs">
                    <div className="flex justify-between py-1 border-b border-slate-100">
                      <span className="text-slate-400">កំណែកម្មវិធី (App Version)៖</span>
                      <span className="font-bold text-indigo-700">{health.appVersion}</span>
                    </div>
                    <div className="flex justify-between py-1 border-b border-slate-100">
                      <span className="text-slate-400">រយៈពេលដំណើរការ (Uptime)៖</span>
                      <span className="font-bold text-slate-700">{health.uptimeFormatted || `${health.uptimeSeconds ?? 0} វិនាទី`}</span>
                    </div>
                    <div className="flex justify-between py-1 border-b border-slate-100">
                      <span className="text-slate-400">កំហុសដែលចាប់បាន (Errors)៖</span>
                      <span className="font-bold text-amber-600">{health.errorLogCount ?? 0} កំហុស</span>
                    </div>
                  </div>
                </div>
              </div>

              {/* Card 3: JVM Memory Usage */}
              <div className="bg-white rounded-2xl p-6 border border-slate-100 shadow-sm flex flex-col justify-between">
                <div>
                  <div className="flex items-center space-x-2.5 mb-4">
                    <div className="p-2 rounded-xl bg-purple-50 text-purple-600">
                      <Cpu className="w-5 h-5" />
                    </div>
                    <div>
                      <h3 className="font-bold text-slate-800 text-sm">អង្គចងចាំម៉ាស៊ីន (JVM Memory)</h3>
                      <p className="text-[11px] text-slate-400">Heap Memory Allocation</p>
                    </div>
                  </div>

                  {(() => {
                    const pct = health.jvmMemoryMaxMb > 0
                      ? Math.round((health.jvmMemoryUsedMb / health.jvmMemoryMaxMb) * 100)
                      : 0;
                    return (
                      <div className="space-y-3">
                        <div className="flex justify-between text-xs">
                          <span className="text-slate-500 font-medium">ទំហំកំពុងប្រើ (Heap Used)៖</span>
                          <span className="font-bold text-slate-800">
                            {health.jvmMemoryUsedMb} MB / {health.jvmMemoryMaxMb} MB ({pct}%)
                          </span>
                        </div>
                        <div className="w-full h-3 bg-slate-100 rounded-full overflow-hidden">
                          <div
                            className={`h-full rounded-full transition-all ${
                              pct > 80 ? 'bg-rose-500' : pct > 60 ? 'bg-amber-500' : 'bg-emerald-500'
                            }`}
                            style={{ width: `${pct}%` }}
                          ></div>
                        </div>
                        <div className="flex justify-between text-[11px] text-slate-400 pt-1">
                          <span>ទំនេរ: {health.jvmMemoryFreeMb} MB</span>
                          <span>អតិបរមា: {health.jvmMemoryMaxMb} MB</span>
                        </div>
                      </div>
                    );
                  })()}
                </div>
              </div>
            </div>
          ) : null}
        </div>
      )}

      {/* ======================================================== */}
      {/* TAB 2: AUDIT LOG VIEWER                                  */}
      {/* ======================================================== */}
      {activeTab === 'AUDIT' && (
        <div className="space-y-4">
          {/* Filter Bar */}
          <div className="bg-white rounded-2xl p-4 border border-slate-100 shadow-sm flex flex-wrap items-center justify-between gap-3 text-xs">
            <div className="flex flex-wrap items-center gap-3">
              {/* User search input */}
              <div className="flex items-center space-x-2 bg-slate-50 border border-slate-200 rounded-xl px-3 py-2 w-52">
                <Search className="w-3.5 h-3.5 text-slate-400" />
                <input
                  type="text"
                  placeholder="ស្វែងរកតាម User..."
                  value={filterUser}
                  onChange={(e) => setFilterUser(e.target.value)}
                  onKeyDown={(e) => e.key === 'Enter' && loadAuditLogs(0)}
                  className="bg-transparent focus:outline-none w-full"
                />
              </div>

              {/* Action Filter */}
              <div className="flex items-center space-x-1.5 bg-slate-50 border border-slate-200 rounded-xl px-3 py-2">
                <Filter className="w-3.5 h-3.5 text-slate-400" />
                <select
                  value={filterAction}
                  onChange={(e) => {
                    setFilterAction(e.target.value);
                  }}
                  className="bg-transparent focus:outline-none cursor-pointer"
                >
                  <option value="ALL">សកម្មភាពទាំងអស់ (ALL)</option>
                  <option value="LOGIN">LOGIN</option>
                  <option value="LOGOUT">LOGOUT</option>
                  <option value="CREATE">CREATE</option>
                  <option value="UPDATE">UPDATE</option>
                  <option value="DELETE">DELETE</option>
                  <option value="APPROVE">APPROVE</option>
                  <option value="CANCEL">CANCEL</option>
                  <option value="SEED_INIT">SEED_INIT</option>
                </select>
              </div>

              {/* Search button */}
              <button
                onClick={() => loadAuditLogs(0)}
                className="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold rounded-xl transition-colors shadow-sm"
              >
                ស្វែងរក
              </button>
            </div>

            <div className="text-slate-500 font-medium">
              សរុប៖ <strong className="text-slate-800">{auditTotal}</strong> កំណត់ហេតុ
            </div>
          </div>

          {/* Table */}
          <div className="bg-white rounded-2xl border border-slate-100 shadow-sm overflow-hidden">
            <div className="overflow-x-auto">
              <table className="w-full text-left text-xs">
                <thead className="bg-slate-50 text-slate-500 font-semibold uppercase text-[10px]">
                  <tr>
                    <th className="py-3 px-4">កាលបរិច្ឆេទ</th>
                    <th className="py-3 px-4">អ្នកប្រតិបត្តិ (User)</th>
                    <th className="py-3 px-4">សកម្មភាព</th>
                    <th className="py-3 px-4">តារាង / Entity</th>
                    <th className="py-3 px-4">ព័ត៌មានលម្អិត</th>
                    <th className="py-3 px-4">IP Address</th>
                    <th className="py-3 px-4 text-center">សកម្មភាព</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {auditLoading ? (
                    <tr>
                      <td colSpan={7} className="py-8 text-center text-slate-400">
                        កំពុងទាញយកកំណត់ហេតុ...
                      </td>
                    </tr>
                  ) : auditLogs.length === 0 ? (
                    <tr>
                      <td colSpan={7} className="py-8 text-center text-slate-400">
                        មិនមានកំណត់ហេតុសវនកម្មដែលត្រូវគ្នានឹងការស្វែងរកទេ
                      </td>
                    </tr>
                  ) : (
                    auditLogs.map((log) => (
                      <tr key={log.id} className="hover:bg-slate-50/60">
                        <td className="py-3 px-4 text-slate-400 font-mono text-[11px] whitespace-nowrap">
                          {log.createdAt ? new Date(log.createdAt).toLocaleString('km-KH') : '-'}
                        </td>
                        <td className="py-3 px-4 font-bold text-slate-800">{log.performedBy}</td>
                        <td className="py-3 px-4">
                          <span
                            className={`px-2 py-0.5 rounded text-[10px] font-bold ${
                              log.actionType === 'LOGIN' || log.actionType === 'APPROVE'
                                ? 'bg-emerald-100 text-emerald-800'
                                : log.actionType === 'DELETE' || log.actionType === 'CANCEL'
                                ? 'bg-rose-100 text-rose-800'
                                : log.actionType === 'UPDATE'
                                ? 'bg-amber-100 text-amber-800'
                                : 'bg-indigo-100 text-indigo-800'
                            }`}
                          >
                            {log.actionType}
                          </span>
                        </td>
                        <td className="py-3 px-4 text-slate-600 font-mono text-[11px]">
                          {log.entityName || '-'} {log.entityId ? `#${log.entityId}` : ''}
                        </td>
                        <td className="py-3 px-4 text-slate-700 max-w-xs truncate" title={log.actionDetailKh}>
                          {log.actionDetailKh || '-'}
                        </td>
                        <td className="py-3 px-4 text-slate-400 font-mono text-[11px]">{log.ipAddress || '-'}</td>
                        <td className="py-3 px-4 text-center">
                          <button
                            onClick={() => setSelectedAuditLog(log)}
                            className="p-1.5 rounded-lg hover:bg-indigo-50 text-indigo-600 transition-colors"
                            title="មើលព័ត៌មានលម្អិត"
                          >
                            <Eye className="w-4 h-4" />
                          </button>
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>

            {/* Pagination Controls */}
            {auditTotalPages > 1 && (
              <div className="p-4 border-t border-slate-100 flex items-center justify-between text-xs text-slate-500">
                <span>
                  ទំព័រ {auditPage + 1} នៃ {auditTotalPages} (សរុប {auditTotal})
                </span>
                <div className="flex items-center space-x-1">
                  <button
                    disabled={auditPage === 0 || auditLoading}
                    onClick={() => loadAuditLogs(auditPage - 1)}
                    className="p-1.5 rounded-lg border border-slate-200 hover:bg-slate-50 disabled:opacity-40"
                  >
                    <ChevronLeft className="w-4 h-4" />
                  </button>
                  <button
                    disabled={auditPage + 1 >= auditTotalPages || auditLoading}
                    onClick={() => loadAuditLogs(auditPage + 1)}
                    className="p-1.5 rounded-lg border border-slate-200 hover:bg-slate-50 disabled:opacity-40"
                  >
                    <ChevronRight className="w-4 h-4" />
                  </button>
                </div>
              </div>
            )}
          </div>

          {/* Audit Detail Modal */}
          {selectedAuditLog && (
            <div className="fixed inset-0 z-50 bg-slate-900/50 backdrop-blur-sm flex items-center justify-center p-4">
              <div className="bg-white rounded-2xl max-w-2xl w-full p-6 shadow-2xl border border-slate-100 max-h-[85vh] overflow-y-auto">
                <div className="flex items-center justify-between pb-4 border-b border-slate-100">
                  <h3 className="font-bold text-slate-800 text-base">ព័ត៌មានលម្អិតសវនកម្ម #{selectedAuditLog.id}</h3>
                  <button
                    onClick={() => setSelectedAuditLog(null)}
                    className="p-1.5 rounded-lg hover:bg-slate-100 text-slate-400 hover:text-slate-600"
                  >
                    ✕
                  </button>
                </div>

                <div className="mt-4 space-y-3 text-xs">
                  <div className="grid grid-cols-2 gap-3 p-3 bg-slate-50 rounded-xl">
                    <div>
                      <span className="text-slate-400 block text-[10px] uppercase">អ្នកប្រតិបត្តិ៖</span>
                      <strong className="text-slate-800 text-sm">{selectedAuditLog.performedBy}</strong>
                    </div>
                    <div>
                      <span className="text-slate-400 block text-[10px] uppercase">កាលបរិច្ឆេទ៖</span>
                      <span className="text-slate-700 font-mono">
                        {new Date(selectedAuditLog.createdAt).toLocaleString('km-KH')}
                      </span>
                    </div>
                    <div>
                      <span className="text-slate-400 block text-[10px] uppercase">សកម្មភាព & អង្គភាព៖</span>
                      <span className="text-slate-700 font-bold">
                        {selectedAuditLog.actionType} - {selectedAuditLog.entityName}
                      </span>
                    </div>
                    <div>
                      <span className="text-slate-400 block text-[10px] uppercase">IP Address៖</span>
                      <span className="text-slate-700 font-mono">{selectedAuditLog.ipAddress || '-'}</span>
                    </div>
                  </div>

                  <div>
                    <span className="text-slate-500 font-semibold block mb-1">ព័ត៌មានប្រតិបត្តិ៖</span>
                    <p className="p-3 bg-slate-50 rounded-xl text-slate-700 border border-slate-100">
                      {selectedAuditLog.actionDetailKh || 'គ្មានព័ត៌មានពិពណ៌នា'}
                    </p>
                  </div>

                  {selectedAuditLog.oldValueJson && (
                    <div>
                      <span className="text-slate-500 font-semibold block mb-1">តម្លៃចាស់ (Old Value JSON)៖</span>
                      <pre className="p-3 bg-slate-900 text-slate-200 rounded-xl overflow-x-auto text-[11px] font-mono">
                        {selectedAuditLog.oldValueJson}
                      </pre>
                    </div>
                  )}

                  {selectedAuditLog.newValueJson && (
                    <div>
                      <span className="text-slate-500 font-semibold block mb-1">តម្លៃថ្មី (New Value JSON)៖</span>
                      <pre className="p-3 bg-slate-900 text-emerald-300 rounded-xl overflow-x-auto text-[11px] font-mono">
                        {selectedAuditLog.newValueJson}
                      </pre>
                    </div>
                  )}
                </div>

                <div className="mt-6 flex justify-end">
                  <button
                    onClick={() => setSelectedAuditLog(null)}
                    className="px-5 py-2 bg-slate-100 hover:bg-slate-200 text-slate-700 font-bold rounded-xl text-xs"
                  >
                    បិទ
                  </button>
                </div>
              </div>
            </div>
          )}
        </div>
      )}

      {/* ======================================================== */}
      {/* TAB 3: RECENT SYSTEM ERRORS                              */}
      {/* ======================================================== */}
      {activeTab === 'ERRORS' && (
        <div className="space-y-4">
          <div className="flex items-center justify-between">
            <h2 className="text-base font-bold text-slate-800">កំណត់ហេតុកំហុសដែលបានកើតឡើងក្នុងប្រព័ន្ធ</h2>
            <button
              onClick={loadErrors}
              disabled={errorsLoading}
              className="flex items-center space-x-1.5 px-3 py-1.5 bg-white border border-slate-200 rounded-xl text-xs font-semibold text-slate-700 hover:bg-slate-50 shadow-sm"
            >
              <RefreshCw className={`w-3.5 h-3.5 ${errorsLoading ? 'animate-spin text-indigo-600' : ''}`} />
              <span>ផ្ទុកឡើងវិញ</span>
            </button>
          </div>

          {errorsLoading ? (
            <div className="p-8 text-center text-slate-400 text-xs">កំពុងទាញយកបញ្ជីកំហុស...</div>
          ) : errors.length === 0 ? (
            <div className="p-12 text-center bg-white rounded-2xl border border-slate-100 text-slate-400 text-xs">
              <CheckCircle2 className="w-10 h-10 text-emerald-500 mx-auto mb-2" />
              <p className="font-bold text-slate-700 text-sm">មិនមានកំហុសថ្មីៗក្នុងប្រព័ន្ធទេ!</p>
              <p className="text-slate-400 mt-0.5">ប្រព័ន្ធកំពុងដំណើរការដោយរលូន និងមានស្ថេរភាព</p>
            </div>
          ) : (
            <div className="space-y-3">
              {errors.map((err) => (
                <div key={err.id} className="bg-white rounded-2xl border border-slate-100 p-4 shadow-sm text-xs">
                  <div className="flex items-start justify-between">
                    <div>
                      <div className="flex items-center space-x-2">
                        <span className="px-2 py-0.5 rounded bg-rose-100 text-rose-800 font-bold text-[10px]">
                          {err.errorType}
                        </span>
                        <span className="font-mono text-slate-400 text-[11px]">
                          {err.httpMethod} {err.requestUri}
                        </span>
                      </div>
                      <p className="font-bold text-slate-800 mt-2 text-sm">{err.errorMessage}</p>
                      <p className="text-slate-400 text-[11px] mt-1">
                        User: <strong>{err.username || 'Anonymous'}</strong> • IP: {err.ipAddress || '-'} • កាលបរិច្ឆេទ៖{' '}
                        {err.createdAt ? new Date(err.createdAt).toLocaleString('km-KH') : '-'}
                      </p>
                    </div>

                    {err.stackTrace && (
                      <button
                        onClick={() => setExpandedErrorId(expandedErrorId === err.id ? null : err.id)}
                        className="px-3 py-1 bg-slate-50 hover:bg-slate-100 border border-slate-200 rounded-lg text-slate-600 font-medium text-[11px]"
                      >
                        {expandedErrorId === err.id ? 'លាក់ Stacktrace' : 'មើល Stacktrace'}
                      </button>
                    )}
                  </div>

                  {expandedErrorId === err.id && err.stackTrace && (
                    <pre className="mt-3 p-3 bg-slate-900 text-rose-300 rounded-xl overflow-x-auto text-[11px] font-mono max-h-64 overflow-y-auto">
                      {err.stackTrace}
                    </pre>
                  )}
                </div>
              ))}
            </div>
          )}
        </div>
      )}

      {/* ======================================================== */}
      {/* TAB 4: SUPPORT CARD SETTINGS                             */}
      {/* ======================================================== */}
      {activeTab === 'SUPPORT_CARD' && (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
          {/* Form */}
          <div className="bg-white rounded-2xl p-6 border border-slate-100 shadow-sm">
            <h3 className="font-bold text-slate-800 text-base mb-1">កែប្រែព័ត៌មានប័ណ្ណជំនួយបច្ចេកវិទ្យា</h3>
            <p className="text-xs text-slate-400 mb-5">
              ព័ត៌មាននេះនឹងត្រូវបានបង្ហាញនៅក្នុង Sidebar Footer សម្រាប់អ្នកប្រើប្រាស់ទូទៅទាក់ទង
            </p>

            {supportSuccess && (
              <div className="p-3 mb-4 bg-emerald-50 border border-emerald-200 rounded-xl text-emerald-800 text-xs flex items-center space-x-2">
                <CheckCircle2 className="w-4 h-4 flex-shrink-0" />
                <span>បានរក្សាទុកព័ត៌មានប័ណ្ណជំនួយដោយជោគជ័យ!</span>
              </div>
            )}

            <form onSubmit={handleSaveSupportCard} className="space-y-4 text-xs">
              <div>
                <label className="block font-bold text-slate-700 mb-1">ឈ្មោះអ្នកជំនួយ / ផ្នែក (Support Name) *</label>
                <input
                  type="text"
                  required
                  value={supportCard.supportName}
                  onChange={(e) => setSupportCard({ ...supportCard, supportName: e.target.value })}
                  placeholder="ឧ. ផ្នែកជំនួយបច្ចេកវិទ្យា (IT Support)"
                  className="w-full px-3 py-2 border border-slate-200 rounded-xl focus:outline-none focus:border-indigo-500 font-medium"
                />
              </div>

              <div>
                <label className="block font-bold text-slate-700 mb-1">លេខទូរស័ព្ទទំនាក់ទំនង (Phone) *</label>
                <input
                  type="text"
                  required
                  value={supportCard.supportPhone}
                  onChange={(e) => setSupportCard({ ...supportCard, supportPhone: e.target.value })}
                  placeholder="ឧ. 012 345 678"
                  className="w-full px-3 py-2 border border-slate-200 rounded-xl focus:outline-none focus:border-indigo-500 font-medium"
                />
              </div>

              <div>
                <label className="block font-bold text-slate-700 mb-1">តេឡេក្រាម (Telegram Username or Link) *</label>
                <input
                  type="text"
                  required
                  value={supportCard.supportTelegram}
                  onChange={(e) => setSupportCard({ ...supportCard, supportTelegram: e.target.value })}
                  placeholder="ឧ. @school_support ឬ https://t.me/support"
                  className="w-full px-3 py-2 border border-slate-200 rounded-xl focus:outline-none focus:border-indigo-500 font-medium"
                />
              </div>

              <div className="pt-2">
                <button
                  type="submit"
                  disabled={supportSaving}
                  className="w-full py-2.5 bg-indigo-600 hover:bg-indigo-700 text-white font-bold rounded-xl shadow-sm transition-colors flex items-center justify-center space-x-1.5"
                >
                  <Save className="w-4 h-4" />
                  <span>{supportSaving ? 'កំពុងរក្សាទុក...' : 'រក្សាទុកការផ្លាស់ប្តូរ'}</span>
                </button>
              </div>
            </form>
          </div>

          {/* Live Preview Card */}
          <div className="bg-slate-900 rounded-2xl p-6 text-white border border-slate-800 flex flex-col justify-between">
            <div>
              <div className="flex items-center space-x-2 text-indigo-400 mb-4">
                <Eye className="w-5 h-5" />
                <h3 className="font-bold text-sm">ទម្រង់មើលផ្ទាល់ (Sidebar Live Preview)</h3>
              </div>
              <p className="text-xs text-slate-400 mb-6">
                នេះជារបៀបដែលប័ណ្ណជំនួយនឹងបង្ហាញនៅក្នុង Sidebar ខាងឆ្វេង៖
              </p>

              {/* Simulated Sidebar Widget */}
              <div className="w-64 bg-slate-800/90 border border-slate-700/70 rounded-xl p-3 text-xs text-slate-300 shadow-inner mx-auto">
                <div className="flex items-center justify-between mb-1.5">
                  <div className="flex items-center space-x-1.5 font-semibold text-indigo-400">
                    <Terminal className="w-3.5 h-3.5" />
                    <span className="truncate max-w-[140px]">{supportCard.supportName || 'ផ្នែកជំនួយ'}</span>
                  </div>
                  <span className="flex h-2 w-2 relative">
                    <span className="animate-ping absolute inline-flex h-full w-full rounded-full bg-emerald-400 opacity-75"></span>
                    <span className="relative inline-flex rounded-full h-2 w-2 bg-emerald-500"></span>
                  </span>
                </div>

                <div className="space-y-1 mb-2 text-[11px] text-slate-400">
                  <div className="flex items-center space-x-1.5">
                    <Phone className="w-3 h-3 text-emerald-400 flex-shrink-0" />
                    <span>{supportCard.supportPhone || '012 345 678'}</span>
                  </div>
                  <div className="flex items-center space-x-1.5">
                    <Send className="w-3 h-3 text-sky-400 flex-shrink-0" />
                    <span className="text-sky-300">{supportCard.supportTelegram || '@school_support'}</span>
                  </div>
                </div>

                <div className="flex items-center justify-between pt-1.5 border-t border-slate-700/50 text-[10px] text-slate-400">
                  <span className="flex items-center text-slate-300">
                    <LifeBuoy className="w-3 h-3 mr-1 text-indigo-400" /> V1.0.0 (Step 15)
                  </span>
                  <span className="text-emerald-400 font-medium flex items-center">
                    <Sparkles className="w-2.5 h-2.5 mr-0.5" /> សកម្ម
                  </span>
                </div>
              </div>
            </div>
            <p className="text-[11px] text-slate-500 text-center mt-6">
              ការកែប្រែនឹងមានប្រសិទ្ធភាពភ្លាមៗនៅលើ Browser ទាំងអស់
            </p>
          </div>
        </div>
      )}

      {/* ======================================================== */}
      {/* TAB 5: SYSTEM SETTINGS                                   */}
      {/* ======================================================== */}
      {activeTab === 'SETTINGS' && (
        <div className="max-w-xl bg-white rounded-2xl p-6 border border-slate-100 shadow-sm">
          <h3 className="font-bold text-slate-800 text-base mb-1">ការកំណត់ទូទៅរបស់ប្រព័ន្ធសាលា</h3>
          <p className="text-xs text-slate-400 mb-5">
            កំណត់លក្ខខណ្ឌស្នូលដូចជា ពិន្ទុមធ្យមភាគជាប់ បុព្វបទវិក្កយបត្រ និងអត្រាប្តូរប្រាក់
          </p>

          {settingsSuccess && (
            <div className="p-3 mb-4 bg-emerald-50 border border-emerald-200 rounded-xl text-emerald-800 text-xs flex items-center space-x-2">
              <CheckCircle2 className="w-4 h-4 flex-shrink-0" />
              <span>បានរក្សាទុកការកំណត់ប្រព័ន្ធដោយជោគជ័យ!</span>
            </div>
          )}

          <form onSubmit={handleSaveSettings} className="space-y-4 text-xs">
            <div>
              <label className="block font-bold text-slate-700 mb-1">
                ពិន្ទុមធ្យមភាគជាប់ប្រចាំឆ្នាំ (Pass Mark) *
              </label>
              <input
                type="number"
                step="0.01"
                min="0"
                max="100"
                required
                value={systemSettings.passMark}
                onChange={(e) => setSystemSettings({ ...systemSettings, passMark: Number(e.target.value) })}
                className="w-full px-3 py-2 border border-slate-200 rounded-xl focus:outline-none focus:border-indigo-500 font-bold"
              />
              <p className="text-[11px] text-slate-400 mt-1">
                សិស្សដែលមានមធ្យមភាគចាប់ពីតម្លៃនេះឡើងទៅ នឹងទទួលបានសិទ្ធិឡើងថ្នាក់ដោយស្វ័យប្រវត្តិ (Step 14)
              </p>
            </div>

            <div>
              <label className="block font-bold text-slate-700 mb-1">
                បុព្វបទលេខបង្កាន់ដៃ (Receipt Prefix) *
              </label>
              <input
                type="text"
                required
                value={systemSettings.receiptPrefix}
                onChange={(e) => setSystemSettings({ ...systemSettings, receiptPrefix: e.target.value })}
                className="w-full px-3 py-2 border border-slate-200 rounded-xl focus:outline-none focus:border-indigo-500 font-mono font-bold"
              />
              <p className="text-[11px] text-slate-400 mt-1">
                អក្សរបុព្វបទសម្រាប់បង្កើតលេខបង្កាន់ដៃទូទាត់ប្រាក់ ឧ. REC-2026-0001
              </p>
            </div>

            <div>
              <label className="block font-bold text-slate-700 mb-1">
                អត្រាប្តូរប្រាក់លំនាំដើម (Default USD to KHR) *
              </label>
              <input
                type="number"
                step="1"
                min="1000"
                max="10000"
                required
                value={systemSettings.defaultExchangeRate}
                onChange={(e) => setSystemSettings({ ...systemSettings, defaultExchangeRate: Number(e.target.value) })}
                className="w-full px-3 py-2 border border-slate-200 rounded-xl focus:outline-none focus:border-indigo-500 font-bold"
              />
              <p className="text-[11px] text-slate-400 mt-1">
                អត្រាប្រាក់រៀលធៀបនឹង ១ ដុល្លារ (USD) ឧ. ៤,១០០ រៀល
              </p>
            </div>

            <div className="pt-2">
              <button
                type="submit"
                disabled={settingsSaving}
                className="w-full py-2.5 bg-indigo-600 hover:bg-indigo-700 text-white font-bold rounded-xl shadow-sm transition-colors flex items-center justify-center space-x-1.5"
              >
                <Save className="w-4 h-4" />
                <span>{settingsSaving ? 'កំពុងរក្សាទុក...' : 'រក្សាទុកការកំណត់'}</span>
              </button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
};
