import { useEffect, useState } from "react";

let pushToast; // simple singleton

export function showToast(msg, ms = 3500) {
  if (pushToast) pushToast(msg, ms);
}

export default function ToastContainer() {
  const [toasts, setToasts] = useState([]);
  useEffect(() => { pushToast = (msg, ms=3500) => {
      const id = Date.now() + Math.random();
      setToasts(t => [...t, { id, msg }]);
      setTimeout(() => setToasts(t => t.filter(x => x.id !== id)), ms);
    };
    return () => { pushToast = null; };
  }, []);
  return (
    <div className="toast-wrap">
      {toasts.map(t => <div key={t.id} className="toast">{t.msg}</div>)}
    </div>
  );
}
