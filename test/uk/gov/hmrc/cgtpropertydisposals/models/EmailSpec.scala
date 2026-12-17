/*
 * Copyright 2026 HM Revenue & Customs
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
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import play.api.libs.json.{JsString, JsSuccess}
import uk.gov.hmrc.cgtpropertydisposals.models.Email.emailValidation

class EmailSpec extends AnyWordSpec with Matchers {

  "Email format" should {

    "accept a valid email address" in {
      JsString("test@example.com")
        .validate[Email] shouldBe
        JsSuccess(Email("test@example.com"))
    }

    "reject an invalid email address" in {
      JsString("invalid-email")
        .validate[Email]
        .isError shouldBe true
    }

    "reject an empty email address" in {
      JsString("")
        .validate[Email]
        .isError shouldBe true
    }

    "reject an email address containing spaces" in {
      JsString("test user@example.com")
        .validate[Email]
        .isError shouldBe true
    }

    "reject an email address exceeding 254 characters" in {
      val email = ("a" * 243) + "@example.com"

      JsString(email)
        .validate[Email]
        .isError shouldBe true
    }

    "accept an email address with exactly 254 characters" in {
      val email = ("a" * 242) + "@example.com"

      JsString(email)
        .validate[Email] shouldBe JsSuccess(Email(email))
    }
  }

  "emailValidation" should {

    "accept a valid email address" in {
      Email.emailValidation(Some("test@example.com")) shouldBe
        Valid(Email("test@example.com"))
    }

    "reject an invalid email address" in {
      emailValidation(Some("invalid-email")) shouldBe
        Invalid(NonEmptyList.one("Invalid email address"))
    }

    "reject an empty email address" in {
      Email.emailValidation(Some("")) shouldBe
        Invalid(NonEmptyList.one("Invalid email address"))
    }

    "reject a missing email address" in {
      Email.emailValidation(None) shouldBe
        Invalid(NonEmptyList.one("Email address is missing"))
    }
  }

}
