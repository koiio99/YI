import { useState } from 'react';
import { BottomNav } from './components/BottomNav';
import { Archive } from './pages/Archive';
import { Today } from './pages/Today';
import { Verify } from './pages/Verify';
import { Wallpaper } from './pages/Wallpaper';
import type { TabKey } from './types/sign';

function App() {
  const [tab, setTab] = useState<TabKey>('today');

  return (
    <div className="frame">
      {tab === 'today' && <Today />}
      {tab === 'verify' && <Verify />}
      {tab === 'archive' && <Archive />}
      {tab === 'wallpaper' && <Wallpaper />}
      <BottomNav active={tab} onChange={setTab} />
    </div>
  );
}

export default App;
