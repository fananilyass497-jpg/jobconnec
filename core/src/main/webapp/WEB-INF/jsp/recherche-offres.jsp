<%@ page language="java" contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<fmt:setBundle basename="messages"/>
<fmt:message key="recherche.titre" var="titre"/>
<t:layout titre="${titre}">
  <h2><fmt:message key="recherche.titre"/></h2>
  <form method="get" action="${pageContext.request.contextPath}/recherche">
    <label><fmt:message key="recherche.ville"/>
      <input name="ville" value="<c:out value='${param.ville}'/>"/></label>
    <label><fmt:message key="recherche.competence"/>
      <input name="competence" value="<c:out value='${param.competence}'/>"/></label>
    <button type="submit"><fmt:message key="recherche.rechercher"/></button>
  </form>

  <c:choose>
    <c:when test="${empty resultats or resultats.total == 0}">
      <p><fmt:message key="recherche.aucun"/></p>
    </c:when>
    <c:otherwise>
      <p><fmt:message key="recherche.resultats"/> : <c:out value="${resultats.total}"/></p>
      <ul>
        <c:forEach var="offre" items="${resultats.contenu}">
          <li><c:out value="${offre.poste}"/> &mdash; <c:out value="${offre.lieu}"/></li>
        </c:forEach>
      </ul>
      <nav>
        <c:if test="${resultats.page > 0}">
          <c:url var="precedent" value="/recherche">
            <c:param name="page" value="${resultats.page - 1}"/>
            <c:param name="ville" value="${param.ville}"/>
            <c:param name="competence" value="${param.competence}"/>
          </c:url>
          <a href="${precedent}"><fmt:message key="recherche.precedent"/></a>
        </c:if>
        <c:if test="${(resultats.page + 1) * 10 < resultats.total}">
          <c:url var="suivant" value="/recherche">
            <c:param name="page" value="${resultats.page + 1}"/>
            <c:param name="ville" value="${param.ville}"/>
            <c:param name="competence" value="${param.competence}"/>
          </c:url>
          <a href="${suivant}"><fmt:message key="recherche.suivant"/></a>
        </c:if>
      </nav>
    </c:otherwise>
  </c:choose>
</t:layout>
