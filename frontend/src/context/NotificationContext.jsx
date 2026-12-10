import { createContext, useCallback, useContext, useEffect, useRef, useState } from 'react';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import toast from 'react-hot-toast';
import { notificationApi } from '../services/aquashareService';
import { getAccessToken } from '../services/api';
import { useAuth } from './AuthContext';

const NotificationContext = createContext(null);

export const NotificationProvider = ({ children }) => {
  const { user } = useAuth();
  const [notifications, setNotifications] = useState([]);
  const [unreadCount, setUnreadCount] = useState(0);
  const clientRef = useRef(null);

  const loadNotifications = useCallback(async () => {
    if (!user) return;
    try {
      const [page, countRes] = await Promise.all([
        notificationApi.getAll(0, 25),
        notificationApi.getUnreadCount(),
      ]);
      setNotifications(page.content || []);
      setUnreadCount(countRes.unreadCount || 0);
    } catch {
      // ignore initial failure
    }
  }, [user]);

  useEffect(() => {
    if (!user) {
      setNotifications([]);
      setUnreadCount(0);
      if (clientRef.current) {
        clientRef.current.deactivate();
        clientRef.current = null;
      }
      return;
    }

    loadNotifications();

    const wsUrl = import.meta.env.VITE_WS_URL || `${window.location.origin}/ws`;
    const token = getAccessToken();
    let client = null;

    try {
      client = new Client({
        webSocketFactory: () => new SockJS(wsUrl),
        connectHeaders: token ? { Authorization: `Bearer ${token}` } : {},
        reconnectDelay: 5000,
        onConnect: () => {
          client.subscribe('/user/queue/notifications', (msg) => {
            try {
              const payload = JSON.parse(msg.body);
              setNotifications((prev) => [payload, ...prev]);
              setUnreadCount((c) => c + 1);
              if (payload.severity === 'CRITICAL') {
                toast.error(`${payload.title}: ${payload.message}`, { duration: 6000 });
              } else {
                toast.success(payload.title);
              }
            } catch {
              // ignore parse error
            }
          });
        },
      });

      client.activate();
      clientRef.current = client;
    } catch {
      // keep app functional even if WebSocket transport fails to initialize
    }

    return () => {
      if (client) client.deactivate();
      clientRef.current = null;
    };
  }, [user, loadNotifications]);

  const markRead = async (id) => {
    await notificationApi.markRead(id);
    setNotifications((prev) => prev.map((n) => (n.id === id ? { ...n, read: true } : n)));
    setUnreadCount((c) => Math.max(0, c - 1));
  };

  const markAllRead = async () => {
    await notificationApi.markAllRead();
    setNotifications((prev) => prev.map((n) => ({ ...n, read: true })));
    setUnreadCount(0);
  };

  return (
    <NotificationContext.Provider value={{ notifications, unreadCount, loadNotifications, markRead, markAllRead }}>
      {children}
    </NotificationContext.Provider>
  );
};

export const useNotifications = () => useContext(NotificationContext);
