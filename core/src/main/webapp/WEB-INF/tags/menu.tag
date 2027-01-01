<%@ tag language="java" pageEncoding="UTF-8" body-content="empty" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%-- Menu selon le rôle : le contrôle réel reste côté serveur (S-06). --%>
<nav>
  <a href="${pageContext.request.contextPath}/recherche"><fmt:message key="menu.recherche"/></a>
  <c:if test="${pageContext.request.isUserInRole('RECRUTEUR')}">
    <a href="${pageContext.request.contextPath}/documents/formulaire"><fmt:message key="menu.documents"/></a>
  </c:if>
</nav>
