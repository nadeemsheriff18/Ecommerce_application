This program simulates a very small e-commerce system with one product and limited stock.
Users can reserve items for 5 seconds and must book within that time.
A reservation only blocks stock temporarily — the stock is reduced permanently only when a booking happens.

All actions are processed in time order.
Before handling each action, the system removes any expired reservations so that stock is always correct.

The available stock is never stored directly.
It is calculated each time from:

available = totalStock - bookedStock - activeReservations


This design keeps the logic simple, avoids overselling, and guarantees correct results even when actions overlap in time.