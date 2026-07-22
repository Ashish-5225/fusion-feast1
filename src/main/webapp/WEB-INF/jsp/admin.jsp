<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.fusionfeast.model.Reservation" %>
<%@ page import="com.fusionfeast.model.Dish" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8"/>
  <title>Fusion Feast Admin</title>
  <link href="https://fonts.googleapis.com/css2?family=DM+Sans:wght@400;500&family=Bebas+Neue&display=swap" rel="stylesheet"/>
  <style>
    :root{--dark:#1a1008;--cream:#f5efe6;--ember:#d94f1e;--gold:#c9973a;}
    *{box-sizing:border-box;margin:0;padding:0;}
    body{font-family:'DM Sans',sans-serif;background:#f0ece4;color:var(--dark);}
    .sidebar{position:fixed;top:0;left:0;bottom:0;width:220px;background:var(--dark);padding:2rem 1.5rem;display:flex;flex-direction:column;gap:1.5rem;}
    .logo{font-family:'Bebas Neue',cursive;font-size:1.8rem;color:var(--cream);}
    .logo span{color:var(--ember);}
    .nav-item{display:flex;align-items:center;gap:.75rem;padding:.7rem 1rem;border-radius:4px;color:rgba(245,239,230,.6);font-size:.9rem;text-decoration:none;transition:background .2s,color .2s;}
    .nav-item:hover,.nav-item.active{background:rgba(217,79,30,.15);color:var(--cream);}
    .dot{width:8px;height:8px;border-radius:50%;background:var(--ember);}
    .main{margin-left:220px;padding:2rem 2.5rem;}
    .page-title{font-family:'Bebas Neue',cursive;font-size:2.2rem;}
    .page-sub{font-size:.85rem;color:rgba(26,16,8,.5);margin-bottom:2rem;}
    .stats{display:grid;grid-template-columns:repeat(4,1fr);gap:1rem;margin-bottom:2rem;}
    .stat-card{background:#fff;border-radius:6px;padding:1.5rem;border-left:4px solid var(--ember);box-shadow:0 2px 8px rgba(0,0,0,.06);}
    .stat-num{font-family:'Bebas Neue',cursive;font-size:2.4rem;color:var(--ember);line-height:1;}
    .stat-lbl{font-size:.75rem;color:rgba(26,16,8,.5);text-transform:uppercase;letter-spacing:.1em;margin-top:.3rem;}
    .error-banner{background:#fdecea;border:1px solid #f5c6c2;color:#a63224;padding:1rem;border-radius:4px;margin-bottom:1.5rem;}
    .section{background:#fff;border-radius:6px;padding:1.5rem;margin-bottom:1.5rem;box-shadow:0 2px 8px rgba(0,0,0,.06);}
    .section-title{font-size:1rem;font-weight:500;margin-bottom:1.2rem;display:flex;align-items:center;gap:.5rem;}
    .badge{font-size:.7rem;background:var(--ember);color:#fff;padding:.2rem .5rem;border-radius:2px;}
    table{width:100%;border-collapse:collapse;font-size:.88rem;}
    th{text-align:left;padding:.7rem 1rem;font-size:.72rem;letter-spacing:.12em;text-transform:uppercase;color:rgba(26,16,8,.45);border-bottom:1px solid #ede5d8;}
    td{padding:.8rem 1rem;border-bottom:1px solid #f5f0e8;vertical-align:middle;}
    tr:last-child td{border-bottom:none;}
    tr:hover td{background:#faf7f3;}
    .badge-confirmed{background:#e6f3e6;color:#2d6e2d;padding:.25rem .6rem;border-radius:2px;font-size:.72rem;}
    .badge-pending{background:#fef3e2;color:#8a5a00;padding:.25rem .6rem;border-radius:2px;font-size:.72rem;}
    .badge-cancelled{background:#fdecea;color:#a63224;padding:.25rem .6rem;border-radius:2px;font-size:.72rem;}
    .badge-completed{background:#e8eaf6;color:#3c47a0;padding:.25rem .6rem;border-radius:2px;font-size:.72rem;}
    .btn-sm{font-size:.72rem;padding:.3rem .7rem;border:none;border-radius:2px;cursor:pointer;font-family:'DM Sans',sans-serif;font-weight:500;margin-right:.3rem;}
    .btn-confirm{background:#4a6741;color:#fff;}
    .btn-cancel{background:#d94f1e;color:#fff;}
    .btn-complete{background:#c9973a;color:#fff;}
    .dish-grid{display:grid;grid-template-columns:repeat(auto-fill,minmax(180px,1fr));gap:1rem;}
    .dish-card-admin{background:#faf7f3;border-radius:4px;padding:1rem;border:1px solid #ede5d8;}
    .no-data{color:rgba(26,16,8,.45);font-size:.9rem;}
  </style>
</head>
<body>
<%
  @SuppressWarnings("unchecked")
  List<Reservation> todaysRes=(List<Reservation>)request.getAttribute("todaysReservations");
  @SuppressWarnings("unchecked")
  List<Reservation> allRes=(List<Reservation>)request.getAttribute("allReservations");
  @SuppressWarnings("unchecked")
  List<Dish> featured=(List<Dish>)request.getAttribute("featuredDishes");
  Integer todayCount=(Integer)request.getAttribute("todayCount");
  String dbError=(String)request.getAttribute("dbError");
  if(todaysRes==null)todaysRes=java.util.Collections.emptyList();
  if(allRes==null)allRes=java.util.Collections.emptyList();
  if(featured==null)featured=java.util.Collections.emptyList();
  if(todayCount==null)todayCount=0;
%>
<div class="sidebar">
  <div class="logo">Fusion<span>Feast</span></div>
  <a href="<%=request.getContextPath()%>/admin" class="nav-item active"><span class="dot"></span>Dashboard</a>
  <a href="<%=request.getContextPath()%>/menu"  class="nav-item"><span class="dot"></span>Menu API</a>
  <a href="<%=request.getContextPath()%>/index.html" class="nav-item"><span class="dot"></span>Website</a>
</div>
<div class="main">
  <div class="page-title">Admin Dashboard</div>
  <div class="page-sub"><%=new java.util.Date()%></div>
  <%if(dbError!=null){%><div class="error-banner">⚠ <%=dbError%></div><%}%>
  <div class="stats">
    <div class="stat-card"><div class="stat-num"><%=todayCount%></div><div class="stat-lbl">Today's Bookings</div></div>
    <div class="stat-card"><div class="stat-num"><%=allRes.stream().filter(r->"confirmed".equals(r.getStatus())).count()%></div><div class="stat-lbl">Confirmed</div></div>
    <div class="stat-card"><div class="stat-num"><%=allRes.stream().filter(r->"pending".equals(r.getStatus())).count()%></div><div class="stat-lbl">Pending</div></div>
    <div class="stat-card"><div class="stat-num"><%=featured.size()%></div><div class="stat-lbl">Featured Dishes</div></div>
  </div>
  <div class="section">
    <div class="section-title">Today's Reservations <span class="badge"><%=todayCount%></span></div>
    <%if(todaysRes.isEmpty()){%><p class="no-data">No reservations for today.</p><%}else{%>
    <table>
      <thead><tr><th>#</th><th>Guest</th><th>Time</th><th>Party</th><th>Table</th><th>Occasion</th><th>Status</th><th>Actions</th></tr></thead>
      <tbody>
        <%for(Reservation r:todaysRes){%>
        <tr>
          <td>#<%=r.getReservationId()%></td>
          <td><strong><%=r.getCustomerName()!=null?r.getCustomerName():"—"%></strong><br/>
          <small style="color:rgba(26,16,8,.4)"><%=r.getCustomerPhone()!=null?r.getCustomerPhone():""%></small></td>
          <td><%=r.getReservationTime()%></td>
          <td><%=r.getGuestCount()%> guests</td>
          <td><%=r.getTableNumber()!=null?r.getTableNumber():"TBD"%></td>
          <td><%=r.getOccasion()!=null?r.getOccasion():"—"%></td>
          <td><span class="badge-<%=r.getStatus()!=null?r.getStatus():"pending"%>"><%=r.getStatus()!=null?r.getStatus():"pending"%></span></td>
          <td>
            <form method="post" action="<%=request.getContextPath()%>/admin" style="display:inline">
              <input type="hidden" name="reservationId" value="<%=r.getReservationId()%>"/>
              <input type="hidden" name="action" value="confirm"/>
              <button class="btn-sm btn-confirm">Confirm</button>
            </form>
            <form method="post" action="<%=request.getContextPath()%>/admin" style="display:inline">
              <input type="hidden" name="reservationId" value="<%=r.getReservationId()%>"/>
              <input type="hidden" name="action" value="complete"/>
              <button class="btn-sm btn-complete">Complete</button>
            </form>
            <form method="post" action="<%=request.getContextPath()%>/admin" style="display:inline">
              <input type="hidden" name="reservationId" value="<%=r.getReservationId()%>"/>
              <input type="hidden" name="action" value="cancel"/>
              <button class="btn-sm btn-cancel">Cancel</button>
            </form>
          </td>
        </tr>
        <%}%>
      </tbody>
    </table>
    <%}%>
  </div>
  <div class="section">
    <div class="section-title">All Reservations</div>
    <table>
      <thead><tr><th>#</th><th>Guest</th><th>Date</th><th>Time</th><th>Party</th><th>Occasion</th><th>Status</th></tr></thead>
      <tbody>
        <%for(Reservation r:allRes){%>
        <tr>
          <td>#<%=r.getReservationId()%></td>
          <td><%=r.getCustomerName()!=null?r.getCustomerName():"—"%></td>
          <td><%=r.getReservationDate()%></td>
          <td><%=r.getReservationTime()%></td>
          <td><%=r.getGuestCount()%></td>
          <td><%=r.getOccasion()!=null?r.getOccasion():"—"%></td>
          <td><span class="badge-<%=r.getStatus()!=null?r.getStatus():"pending"%>"><%=r.getStatus()!=null?r.getStatus():"pending"%></span></td>
        </tr>
        <%}%>
      </tbody>
    </table>
  </div>
  <div class="section">
    <div class="section-title">Featured Dishes</div>
    <div class="dish-grid">
      <%for(Dish d:featured){%>
      <div class="dish-card-admin">
        <div style="font-size:2rem"><%=d.getIcon()!=null?d.getIcon():"🍽"%></div>
        <div style="font-size:.72rem;color:rgba(26,16,8,.45);text-transform:uppercase"><%=d.getCategoryName()%></div>
        <div style="font-weight:500"><%=d.getName()%></div>
        <div style="color:var(--ember);font-weight:500"><%=d.getFormattedPrice()%></div>
      </div>
      <%}%>
    </div>
  </div>
</div>
</body>
</html>
