/*
 * Copyright 2024 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.cgtpropertydisposals.models

import cats.data.NonEmptyList
import cats.data.Validated.{Invalid, Valid}
import play.api.libs.json.{Format, JsString, JsonValidationError, Reads, Writes}

import java.util.function.Predicate

final case class Email(value: String)

object Email {

  private val emailRegex: Predicate[String] =
    """^[a-zA-Z0-9\.!#$%&'*+/=?^_`{|}~-]+@[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?(?:\.[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?)*$""".r.pattern
      .asPredicate()

  private val emailMaxLength = 254

  private def isValidEmail(email: String): Boolean =
    email.nonEmpty &&
      email.length <= emailMaxLength &&
      emailRegex.test(email)

  implicit val format: Format[Email] = Format(
    implicitly[Reads[String]]
      .filter(JsonValidationError("Invalid email address"))(
        isValidEmail
      )
      .map(Email(_)),
    Writes[Email](email => JsString(email.value))
  )

  def emailValidation(
    email: Option[String]
  ): Validation[Email] =
    email match {
      case Some(emailAddress) if isValidEmail(emailAddress) =>
        Valid(Email(emailAddress))

      case Some(_) =>
        Invalid(NonEmptyList.one("Invalid email address"))

      case None =>
        Invalid(NonEmptyList.one("Email address is missing"))
    }
}
